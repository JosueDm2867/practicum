package snp.sipeip.sipeip2.service.Rol;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.prepost.PreAuthorize;
import snp.sipeip.sipeip2.dto.Rol.*;
import snp.sipeip.sipeip2.model.Rol.Rol;
import snp.sipeip.sipeip2.model.Permiso.Permiso;
import snp.sipeip.sipeip2.repository.Rol.RolRepository;
import snp.sipeip.sipeip2.repository.Permiso.PermisoRepository;
import snp.sipeip.sipeip2.repository.Usuario.UsuarioRepository;
import java.util.*;
import java.text.Normalizer;
@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
@PreAuthorize("isAuthenticated() and principal.rol.codigo == 'ADMIN'")
public class RolServiceImpl implements RolService {
    private final RolRepository repository;
    private final PermisoRepository permisoRepository;
    private final UsuarioRepository usuarioRepository;
    private static final Set<String> BASE = Set.of("ADMIN", "TECNICO_PLANIFICACION", "REVISOR_INSTITUCIONAL", "AUTORIDAD_VALIDANTE", "USUARIO_EXTERNO", "AUDITOR");
    @Override public List<RolResponse> listarTodos() {
        return repository.findAll(Sort.by("nombre")).stream().map(RolResponse::from).toList();
    }
    @Override public Page<RolResponse> listarPaginado(String buscar, String estado, Pageable pageable) {
        return repository.buscar(buscar.trim(), estado.isBlank()?"":validarEstado(estado), pageable).map(RolResponse::from);
    }
    @Override public RolResponse obtenerPorId(Long id) { return RolResponse.from(buscar(id)); }
    @Override @Transactional public RolResponse crear(RolRequest req) {
        String nombre = validarNombre(req.nombre());
        if(repository.existsByNombreIgnoreCase(nombre)) throw error(HttpStatus.CONFLICT,"Ya existe un rol con ese nombre");
        String codigo = Normalizer.normalize(nombre, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_").replaceAll("^_+|_+$", "");
        if(codigo.isBlank() || codigo.length()>60 || BASE.contains(codigo) || repository.existsByCodigo(codigo)) throw error(HttpStatus.CONFLICT,"El nombre genera un código reservado, inválido o existente");
        Rol rol = Rol.builder().codigo(codigo).nombre(nombre).descripcion(req.descripcion()).estado(req.estado()==null?"ACTIVO":validarEstado(req.estado())).build();
        return RolResponse.from(repository.save(rol));
    }
    @Override @Transactional public RolResponse actualizar(Long id, RolRequest req) {
        Rol rol=buscar(id);
        String nombre=validarNombre(req.nombre());
        if(repository.existsByNombreIgnoreCaseAndIdRolNot(nombre,id)) throw error(HttpStatus.CONFLICT,"Ya existe un rol con ese nombre");
        if(esAdmin(rol) && !rol.getNombre().equals(nombre)) throw error(HttpStatus.CONFLICT,"No se puede renombrar el rol administrador en esta etapa");
        if(!esAdmin(rol) && (nombre.equalsIgnoreCase("Admin") || nombre.equalsIgnoreCase("Administrador"))) throw error(HttpStatus.CONFLICT,"Nombre reservado");
        if(req.estado()!=null) aplicarEstado(rol,validarEstado(req.estado()));
        rol.setNombre(nombre); rol.setDescripcion(req.descripcion());
        return RolResponse.from(repository.save(rol));
    }
    @Override @Transactional public RolResponse cambiarEstado(Long id,String estado) {
        Rol rol=buscar(id); aplicarEstado(rol,validarEstado(estado));
        return RolResponse.from(repository.save(rol));
    }
    @Override @Transactional public void eliminar(Long id) {
        Rol rol=buscar(id);
        if(BASE.contains(rol.getCodigo())) throw error(HttpStatus.CONFLICT,"No se puede eliminar un rol institucional base");
        if(usuarioRepository.existsByRol_IdRol(id)) throw error(HttpStatus.CONFLICT,"El rol tiene usuarios asociados");
        rol.getPermisos().clear(); repository.delete(rol);
    }
    @Override public List<PermisoResponse> obtenerPermisos(Long id) { return convertir(buscar(id)); }
    @Override @Transactional public List<PermisoResponse> asignarPermisos(Long id, AsignarPermisosRequest req) {
        Rol rol=buscar(id);
        if(esAdmin(rol)) throw error(HttpStatus.CONFLICT,"Los privilegios administrativos esenciales no se modifican desde esta operación");
        List<Permiso> permisos=permisoRepository.findAllById(req.idsPermisos());
        if(permisos.size()!=req.idsPermisos().size() || permisos.stream().anyMatch(p->!p.isActivo())) throw error(HttpStatus.BAD_REQUEST,"Hay permisos inexistentes o inactivos");
        if(permisos.stream().anyMatch(p->p.getCodigo().startsWith("ROL_") || p.getCodigo().startsWith("USUARIO_") || p.getCodigo().startsWith("PERMISO_") || p.getCodigo().startsWith("ROLE_"))) throw error(HttpStatus.FORBIDDEN,"Los permisos administrativos son exclusivos del administrador");
        rol.getPermisos().clear(); rol.getPermisos().addAll(permisos);
        repository.save(rol); return convertir(rol);
    }
    private List<PermisoResponse> convertir(Rol r) { return r.getPermisos().stream().sorted(Comparator.comparing(Permiso::getCodigo)).map(PermisoResponse::from).toList(); }
    private Rol buscar(Long id) { return repository.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Rol no encontrado")); }
    private boolean esAdmin(Rol r) { return "ADMIN".equals(r.getCodigo()); }
    private void aplicarEstado(Rol r,String estado) { if(esAdmin(r) && !"ACTIVO".equals(estado)) throw error(HttpStatus.CONFLICT,"No se puede desactivar el rol administrador"); r.setEstado(estado); }
    private String validarNombre(String nombre) { if(nombre==null || nombre.isBlank() || nombre.trim().length()>150) throw error(HttpStatus.BAD_REQUEST,"Nombre de rol inválido"); return nombre.trim(); }
    private String validarEstado(String estado) { if(estado==null) throw error(HttpStatus.BAD_REQUEST,"Estado obligatorio"); String s=estado.trim().toUpperCase(Locale.ROOT); if(!Set.of("ACTIVO","INACTIVO").contains(s)) throw error(HttpStatus.BAD_REQUEST,"Estado inválido"); return s; }
    private ResponseStatusException error(HttpStatus status,String mensaje) { return new ResponseStatusException(status,mensaje); }
}

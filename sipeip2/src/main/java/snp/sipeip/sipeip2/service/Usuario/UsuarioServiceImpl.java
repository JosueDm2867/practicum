package snp.sipeip.sipeip2.service.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.*;
import snp.sipeip.sipeip2.model.Usuario.Usuario;
import snp.sipeip.sipeip2.model.Rol.Rol;
import snp.sipeip.sipeip2.repository.Usuario.UsuarioRepository;
import snp.sipeip.sipeip2.repository.Rol.RolRepository;
import snp.sipeip.sipeip2.dto.Usuario.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
@Service @RequiredArgsConstructor @Transactional(readOnly=true)
@PreAuthorize("isAuthenticated() and principal.rol.codigo == 'ADMIN'")
public class UsuarioServiceImpl implements UsuarioService {
 private final UsuarioRepository repo;
 private final RolRepository roles;
 private final PasswordEncoder encoder;
 private final JdbcTemplate jdbc;
 private ResponseStatusException error(HttpStatus status,String msg){return new ResponseStatusException(status,msg);}
 // PostgreSQL: serializa cambios administrativos de usuarios dentro de la transacción.
 private void bloquear(){jdbc.execute("LOCK TABLE usuarios, unidad_organizacional IN SHARE ROW EXCLUSIVE MODE");}
 private String estado(String s){if(s==null || !Set.of("ACTIVO","INACTIVO").contains(s.toUpperCase(Locale.ROOT)))throw error(HttpStatus.BAD_REQUEST,"Estado inválido");return s.toUpperCase(Locale.ROOT);}
 @Override public List<Usuario> listarTodos(){return repo.findAll(Sort.by("nombre","id"));}
 @Override public Usuario buscarPorId(Long id){return repo.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Usuario no encontrado"));}
 @Override public Page<UsuarioResponse> paginar(String buscar,String estado,Long rol,Pageable page){return repo.buscar(buscar.trim(),estado.isBlank()?"":estado(estado),rol,page).map(UsuarioResponse::from);}
 private void proteger(Usuario u,String nuevoEstado,Rol nuevoRol){if(u.isEnabled() && "ADMIN".equals(u.getRol().getCodigo()) && (!"ACTIVO".equals(nuevoEstado)||!"ADMIN".equals(nuevoRol.getCodigo())) && repo.countByEstadoIgnoreCaseAndRol_CodigoAndRol_EstadoIgnoreCase("ACTIVO","ADMIN","ACTIVO")<=1)throw error(HttpStatus.CONFLICT,"No se puede desactivar ni cambiar el rol del último administrador activo");}
 private void validarResponsable(Long id,String estado,Long unidad){
 var filas=jdbc.queryForList("SELECT id_unidad_organizacional FROM unidad_organizacional WHERE id_responsable=?",id);
 if(!filas.isEmpty()&&(!"ACTIVO".equals(estado)||!Objects.equals(((Number)filas.get(0).get("id_unidad_organizacional")).longValue(),unidad)))throw error(HttpStatus.CONFLICT,"Retire o cambie primero el responsable desde Unidades organizacionales");
 }
 private void clave(Usuario u,String raw,boolean nuevo){if(raw==null||raw.isEmpty()){if(nuevo)throw error(HttpStatus.BAD_REQUEST,"La contraseña es obligatoria");return;}if(raw.length()<12||raw.getBytes(StandardCharsets.UTF_8).length>72||raw.isBlank())throw error(HttpStatus.BAD_REQUEST,"La contraseña debe tener al menos 12 caracteres y un máximo de 72 bytes UTF-8");u.setPassword(encoder.encode(raw));}
 private Usuario aplicar(Long id,UsuarioRequest req){bloquear();boolean nuevo=id==null;Usuario u=nuevo?new Usuario():buscarPorId(id);String correo=req.correo().trim();String cedula=req.cedula().trim();String st=estado(req.estado());if(!nuevo&&!correo.equals(u.getCorreo()))throw error(HttpStatus.BAD_REQUEST,"El correo de una cuenta existente no se puede cambiar en esta versión");if(nuevo?repo.existsByCorreoIgnoreCase(correo):repo.existsByCorreoIgnoreCaseAndIdNot(correo,id))throw error(HttpStatus.CONFLICT,"El correo ya existe");if(nuevo?repo.existsByCedula(cedula):repo.existsByCedulaAndIdNot(cedula,id))throw error(HttpStatus.CONFLICT,"La cédula ya existe");Rol r=roles.findById(req.idRol()).orElseThrow(()->error(HttpStatus.BAD_REQUEST,"Rol inexistente"));if(!r.isActivo()&&(nuevo||"ACTIVO".equals(st)||!r.getIdRol().equals(u.getRol().getIdRol())))throw error(HttpStatus.BAD_REQUEST,"Seleccione un rol activo");if(!nuevo)proteger(u,st,r);u.setNombre(req.nombre().trim());u.setApellido(req.apellido().trim());u.setCorreo(correo);u.setCedula(cedula);u.setEstado(st);u.setRol(r);clave(u,req.password(),nuevo);
 Long unidad=req.idUnidadOrganizacional();
 if(unidad!=null && jdbc.queryForObject("SELECT count(*) FROM unidad_organizacional x JOIN entidad e ON e.id_entidad=x.id_entidad WHERE x.id_unidad_organizacional=? AND upper(x.estado)='ACTIVO' AND upper(e.estado)='ACTIVO'",Long.class,unidad)==0)throw error(HttpStatus.BAD_REQUEST,"Seleccione una unidad y entidad activas");
 if(!nuevo)validarResponsable(id,st,unidad);
 Usuario saved=repo.saveAndFlush(u);
 jdbc.update("UPDATE usuarios SET id_unidad_organizacional=? WHERE id=?",unidad,saved.getId());
 return saved;}
 @Override @Transactional public UsuarioResponse crear(UsuarioRequest req){return UsuarioResponse.from(aplicar(null,req));}
 @Override @Transactional public UsuarioResponse actualizar(Long id,UsuarioRequest req){return UsuarioResponse.from(aplicar(id,req));}
 @Override @Transactional public UsuarioResponse cambiarEstado(Long id,String estado){bloquear();Usuario u=buscarPorId(id);String st=estado(estado);if("ACTIVO".equals(st)&&!u.getRol().isActivo())throw error(HttpStatus.BAD_REQUEST,"El rol está inactivo");proteger(u,st,u.getRol());validarResponsable(id,st,jdbc.queryForObject("SELECT id_unidad_organizacional FROM usuarios WHERE id=?",Long.class,id));u.setEstado(st);return UsuarioResponse.from(repo.saveAndFlush(u));}
 // Compatibilidad con llamadas existentes; no guardar entidades recibidas directamente.
 @Override @Transactional public Usuario guardar(Usuario u){return aplicar(u.getId(),new UsuarioRequest(u.getNombre(),u.getApellido(),u.getCedula(),u.getCorreo(),u.getPassword(),u.getEstado(),u.getRol().getIdRol(),u.getId()==null?null:jdbc.queryForObject("SELECT id_unidad_organizacional FROM usuarios WHERE id=?",Long.class,u.getId())));}
 @Override @Transactional public void eliminar(Long id){cambiarEstado(id,"INACTIVO");}
}

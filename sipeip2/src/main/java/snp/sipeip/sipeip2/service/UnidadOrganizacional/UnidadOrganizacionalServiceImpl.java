package snp.sipeip.sipeip2.service.UnidadOrganizacional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import snp.sipeip.sipeip2.model.UnidadOrganizacional.UnidadOrganizacional;
import snp.sipeip.sipeip2.repository.UnidadOrganizacional.UnidadOrganizacionalRepository;
import snp.sipeip.sipeip2.repository.Entidad.EntidadRepository;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class UnidadOrganizacionalServiceImpl implements UnidadOrganizacionalService {
    private final UnidadOrganizacionalRepository repository;
    private final EntidadRepository entidades;
    private final JdbcTemplate jdbc;
    private ResponseStatusException error(HttpStatus s,String m){return new ResponseStatusException(s,m);}
    private UnidadOrganizacional obtener(Long id){return repository.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Unidad no encontrada"));}
    private void bloquear(){jdbc.execute("LOCK TABLE usuarios, unidad_organizacional IN SHARE ROW EXCLUSIVE MODE");}
    private String texto(String s,int max,boolean obligatorio){String v=s==null?"":s.trim();if(v.length()>max||(obligatorio&&v.isEmpty()))throw error(HttpStatus.BAD_REQUEST,"Revise los campos obligatorios y su longitud");return v;}
    private String estado(String s){String e=s==null?"":s.trim().toUpperCase(Locale.ROOT);if(!Set.of("ACTIVO","INACTIVO").contains(e))throw error(HttpStatus.BAD_REQUEST,"Estado inválido");return e;}
    public List<UnidadOrganizacional> listar(){return repository.findAll(Sort.by("nombre"));}
    public Optional<UnidadOrganizacional> buscarPorId(Long id){return repository.findById(id);}
    public Page<UnidadOrganizacional> buscar(Long entidad,String buscar,String estado,Long padre,Pageable p){return repository.buscar(entidad,buscar.trim(),estado.trim().toUpperCase(Locale.ROOT),padre,p);}
    @Transactional
    public UnidadOrganizacional guardar(UnidadOrganizacional input){bloquear();return guardarInterno(input);}
    private UnidadOrganizacional guardarInterno(UnidadOrganizacional input){
        Long id=input.getIdUnidadOrganizacional();
        var u=id==null?new UnidadOrganizacional():obtener(id);
        if(input.getEntidad()==null||input.getEntidad().getIdEntidad()==null)throw error(HttpStatus.BAD_REQUEST,"Seleccione una entidad");
        Long eid=input.getEntidad().getIdEntidad();
        var entidad=entidades.findById(eid).orElseThrow(()->error(HttpStatus.BAD_REQUEST,"Entidad inexistente"));
        if(id!=null&&!Objects.equals(u.getEntidad().getIdEntidad(),eid))throw error(HttpStatus.CONFLICT,"No se puede trasladar una unidad existente a otra entidad");
        String e=estado(input.getEstado());
        String codigo=texto(input.getCodigo(),50,true);
        String nombre=texto(input.getNombre(),255,true);
        if(repository.contarCodigo(eid,codigo,id)>0)throw error(HttpStatus.CONFLICT,"Código duplicado en esta entidad");
        if("ACTIVO".equals(e)&&!"ACTIVO".equalsIgnoreCase(entidad.getEstado()))throw error(HttpStatus.CONFLICT,"La entidad está inactiva");
        Long padre=input.getIdUnidadPadre(), cursor=padre;
        Set<Long> vistos=new HashSet<>();
        while(cursor!=null){
            if(Objects.equals(id,cursor)||!vistos.add(cursor))throw error(HttpStatus.CONFLICT,"La jerarquía no puede contener ciclos");
            var superior=obtener(cursor);
            if(!Objects.equals(superior.getEntidad().getIdEntidad(),eid))throw error(HttpStatus.BAD_REQUEST,"La unidad superior debe pertenecer a la misma entidad");
            if("ACTIVO".equals(e)&&!"ACTIVO".equalsIgnoreCase(superior.getEstado()))throw error(HttpStatus.CONFLICT,"La unidad superior está inactiva");
            cursor=superior.getIdUnidadPadre();
        }
        if(id!=null&&"INACTIVO".equals(e)&&jdbc.queryForObject("SELECT count(*) FROM usuarios WHERE id_unidad_organizacional=? AND upper(estado)='ACTIVO'",Long.class,id)>0)throw error(HttpStatus.CONFLICT,"Reasigne primero los usuarios activos de esta unidad");
        if(id!=null&&"INACTIVO".equals(e)&&repository.existsByIdUnidadPadreAndEstadoIgnoreCase(id,"ACTIVO"))throw error(HttpStatus.CONFLICT,"Desactive primero las subunidades activas");
        String correo=texto(input.getCorreo(),255,false);
        if(!correo.isEmpty()&&!correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))throw error(HttpStatus.BAD_REQUEST,"Correo inválido");
        u.setCodigo(codigo);u.setNombre(nombre);u.setEntidad(entidad);u.setIdUnidadPadre(padre);u.setEstado(e);
        Long responsable=input.getIdResponsable();
        if(responsable!=null){
            if(!"ACTIVO".equals(e))throw error(HttpStatus.CONFLICT,"Una unidad inactiva no puede tener responsable asignado");
            var candidatos=jdbc.queryForList("SELECT u.id, u.id_unidad_organizacional, concat_ws(' ',u.nombre,u.apellido) AS nombre FROM usuarios u JOIN roles r ON r.id_rol=u.id_rol WHERE u.id=? AND upper(u.estado)='ACTIVO' AND upper(r.estado)='ACTIVO'",responsable);
            if(candidatos.isEmpty())throw error(HttpStatus.BAD_REQUEST,"Seleccione un usuario y rol activos");
            Object asignada=candidatos.get(0).get("id_unidad_organizacional");
            if(asignada!=null&&!Objects.equals(((Number)asignada).longValue(),id))throw error(HttpStatus.CONFLICT,"El usuario pertenece a otra unidad; reasígnelo primero desde Usuarios");
            u.setResponsable((String)candidatos.get(0).get("nombre"));
        }else if(u.getIdResponsable()!=null){u.setResponsable(null);}
        u.setIdResponsable(null);
        u.setTelefonoInterno(texto(input.getTelefonoInterno(),255,false));u.setCorreo(correo);
        if(id==null)u.setFechaCreacion(LocalDateTime.now());u.setFechaActualizacion(LocalDateTime.now());
        var guardada=repository.saveAndFlush(u);
        if(responsable!=null){
            jdbc.update("UPDATE usuarios SET id_unidad_organizacional=?, fecha_actualizacion=CURRENT_TIMESTAMP WHERE id=?",guardada.getIdUnidadOrganizacional(),responsable);
            guardada.setIdResponsable(responsable);
            repository.saveAndFlush(guardada);
        }
        return guardada;
    }
    @Transactional public UnidadOrganizacional cambiarEstado(Long id,String e){bloquear();var u=obtener(id);u.setEstado(estado(e));if("INACTIVO".equalsIgnoreCase(e)&&u.getIdResponsable()!=null){u.setIdResponsable(null);u.setResponsable(null);}return guardarInterno(u);}
    @Transactional public void eliminar(Long id){cambiarEstado(id,"INACTIVO");}
}

package snp.sipeip.sipeip2.service.Entidad;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.*;
import snp.sipeip.sipeip2.model.Entidad.Entidad;
import snp.sipeip.sipeip2.repository.Entidad.EntidadRepository;
import java.util.*;
@Service
public class EntidadServiceImpl implements EntidadService {
 private final EntidadRepository repo;
 private final snp.sipeip.sipeip2.service.Clasificacion.ClasificacionService clasificacion;
 public EntidadServiceImpl(EntidadRepository repo,snp.sipeip.sipeip2.service.Clasificacion.ClasificacionService clasificacion){this.repo=repo;this.clasificacion=clasificacion;}
 public List<Entidad> listarTodas(){return repo.findAll(Sort.by("nombre","idEntidad"));}
 public Entidad buscarPorId(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Entidad no encontrada"));}
 public Page<Entidad> buscar(String q,String estado,String subsector,String nivel,Pageable pageable){return repo.buscar(q.trim(),estado.trim().toUpperCase(Locale.ROOT),subsector.trim(),nivel.trim(),pageable);}
 private String requerido(String v,String campo){if(v==null||v.isBlank()||v.trim().length()>255)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,campo+" es obligatorio y admite hasta 255 caracteres");return v.trim();}
 private String estadoValido(String v){String s=requerido(v,"Estado").toUpperCase(Locale.ROOT);if(!Set.of("ACTIVO","INACTIVO").contains(s))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Estado inválido");return s;}
 @Transactional
 public Entidad guardar(Entidad datos){clasificacion.bloquear();Long id=datos.getIdEntidad();Entidad e=id==null?new Entidad():buscarPorId(id);String codigo=requerido(datos.getCodigo(),"Código");if(id==null?repo.existsByCodigoIgnoreCase(codigo):repo.existsByCodigoIgnoreCaseAndIdEntidadNot(codigo,id))throw new ResponseStatusException(HttpStatus.CONFLICT,"Código institucional duplicado");e.setCodigo(codigo);e.setNombre(requerido(datos.getNombre(),"Nombre"));var sub=clasificacion.subsectorActivo(datos.getIdSubsector());e.setIdSubsector(sub.id());e.setSubsector(sub.nombre());e.setNivelGobierno(requerido(datos.getNivelGobierno(),"Nivel de gobierno"));e.setEstado(estadoValido(datos.getEstado()));return repo.save(e);}
 @Transactional public Entidad cambiarEstado(Long id,String estado){clasificacion.bloquear();Entidad e=buscarPorId(id);String nuevo=estadoValido(estado);if("ACTIVO".equals(nuevo))clasificacion.subsectorActivo(e.getIdSubsector());e.setEstado(nuevo);return repo.save(e);}
 @Transactional public void eliminar(Long id){cambiarEstado(id,"INACTIVO");}
}

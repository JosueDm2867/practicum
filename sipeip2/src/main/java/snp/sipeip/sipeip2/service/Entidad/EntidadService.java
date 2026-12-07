package snp.sipeip.sipeip2.service.Entidad;
import snp.sipeip.sipeip2.model.Entidad.Entidad;
import java.util.List;
import org.springframework.data.domain.*;
public interface EntidadService {
 List<Entidad> listarTodas();
 Entidad guardar(Entidad entidad);
 Entidad buscarPorId(Long id);
 void eliminar(Long id);
 Page<Entidad> buscar(String q,String estado,String subsector,String nivel,Pageable pageable);
 Entidad cambiarEstado(Long id,String estado);
}

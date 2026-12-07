package snp.sipeip.sipeip2.service.UnidadOrganizacional;
import snp.sipeip.sipeip2.model.UnidadOrganizacional.UnidadOrganizacional;
import org.springframework.data.domain.*;
import java.util.*;
public interface UnidadOrganizacionalService {
    List<UnidadOrganizacional> listar();
    Optional<UnidadOrganizacional> buscarPorId(Long id);
    UnidadOrganizacional guardar(UnidadOrganizacional unidad);
    void eliminar(Long id);
    Page<UnidadOrganizacional> buscar(Long entidad, String buscar, String estado, Long padre, Pageable pageable);
    UnidadOrganizacional cambiarEstado(Long id,String estado);
}

package snp.sipeip.sipeip2.service.Rol;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import snp.sipeip.sipeip2.dto.Rol.*;
public interface RolService {
    List<RolResponse> listarTodos();
    Page<RolResponse> listarPaginado(String buscar, String estado, Pageable pageable);
    RolResponse obtenerPorId(Long id);
    RolResponse crear(RolRequest request);
    RolResponse actualizar(Long id, RolRequest request);
    RolResponse cambiarEstado(Long id, String estado);
    void eliminar(Long id);
    List<PermisoResponse> obtenerPermisos(Long id);
    List<PermisoResponse> asignarPermisos(Long id, AsignarPermisosRequest request);
}

package snp.sipeip.sipeip2.repository.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import snp.sipeip.sipeip2.model.Permiso.Permiso;
import java.util.*;
public interface PermisoRepository extends JpaRepository<Permiso,Long> {
    Optional<Permiso> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
    List<Permiso> findByEstadoIgnoreCase(String estado);
    Page<Permiso> findByModuloIgnoreCase(String modulo, Pageable pageable);
    Page<Permiso> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);
    @Query("select p from Permiso p where (:modulo = '' or lower(p.modulo)=lower(:modulo)) and (lower(p.nombre) like lower(concat('%',:buscar,'%')) or lower(p.codigo) like lower(concat('%',:buscar,'%')))")
    Page<Permiso> buscar(@Param("modulo") String modulo,@Param("buscar") String buscar,Pageable pageable);
}

package snp.sipeip.sipeip2.repository.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import snp.sipeip.sipeip2.model.Rol.Rol;
public interface RolRepository extends JpaRepository<Rol, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdRolNot(String nombre, Long idRol);
    boolean existsByCodigo(String codigo);
    @Query("select r from Rol r where (:estado = '' or upper(r.estado) = :estado) and (lower(r.nombre) like lower(concat('%', :buscar, '%')) or lower(r.codigo) like lower(concat('%', :buscar, '%')))")
    Page<Rol> buscar(@Param("buscar") String buscar, @Param("estado") String estado, Pageable pageable);
}

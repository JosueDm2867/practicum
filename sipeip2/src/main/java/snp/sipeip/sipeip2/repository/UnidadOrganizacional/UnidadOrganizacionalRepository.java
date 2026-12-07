package snp.sipeip.sipeip2.repository.UnidadOrganizacional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import org.springframework.data.repository.query.Param;
import snp.sipeip.sipeip2.model.UnidadOrganizacional.UnidadOrganizacional;

public interface UnidadOrganizacionalRepository extends JpaRepository<UnidadOrganizacional, Long> {
    @Query("""
        select u from UnidadOrganizacional u where
        (:entidad is null or u.entidad.idEntidad = :entidad)
        and (:buscar = '' or lower(coalesce(u.nombre,'')) like concat('%', lower(:buscar), '%')
             or lower(coalesce(u.codigo,'')) like concat('%', lower(:buscar), '%')
             or lower(coalesce(u.responsable,'')) like concat('%', lower(:buscar), '%'))
        and (:estado = '' or upper(u.estado) = :estado)
        and (:padre = -1 or (:padre = 0 and u.idUnidadPadre is null) or u.idUnidadPadre = :padre)
        """)
    Page<UnidadOrganizacional> buscar(@Param("entidad") Long entidad, @Param("buscar") String buscar,
        @Param("estado") String estado, @Param("padre") Long padre, Pageable pageable);
    @Query("select count(u) from UnidadOrganizacional u where u.entidad.idEntidad = :entidad and lower(trim(u.codigo)) = lower(trim(:codigo)) and (:id is null or u.idUnidadOrganizacional <> :id)")
    long contarCodigo(@Param("entidad") Long entidad,@Param("codigo") String codigo,@Param("id") Long id);
    boolean existsByIdUnidadPadreAndEstadoIgnoreCase(Long id, String estado);
}

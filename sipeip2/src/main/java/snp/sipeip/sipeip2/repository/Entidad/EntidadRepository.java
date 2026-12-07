package snp.sipeip.sipeip2.repository.Entidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import snp.sipeip.sipeip2.model.Entidad.Entidad;
public interface EntidadRepository extends JpaRepository<Entidad,Long> {
 boolean existsByCodigoIgnoreCase(String codigo);
 boolean existsByCodigoIgnoreCaseAndIdEntidadNot(String codigo, Long id);
 @Query("select e from Entidad e where (:q = '' or lower(e.nombre) like lower(concat('%',:q,'%')) or lower(e.codigo) like lower(concat('%',:q,'%'))) and (:estado = '' or upper(e.estado) = :estado) and (:subsector = '' or lower(e.subsector) like lower(concat('%',:subsector,'%'))) and (:nivel = '' or lower(e.nivelGobierno) like lower(concat('%',:nivel,'%')))")
 Page<Entidad> buscar(@Param("q") String q,@Param("estado") String estado,@Param("subsector") String subsector,@Param("nivel") String nivel, Pageable pageable);
}

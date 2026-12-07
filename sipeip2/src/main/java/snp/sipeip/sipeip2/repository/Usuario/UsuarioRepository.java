package snp.sipeip.sipeip2.repository.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import snp.sipeip.sipeip2.model.Usuario.Usuario;
public interface UsuarioRepository extends JpaRepository<Usuario,Long>{
 @EntityGraph(attributePaths={"rol","rol.permisos"}) Optional<Usuario> findByCorreo(String correo);
 boolean existsByRol_IdRol(Long idRol);
 boolean existsByCorreoIgnoreCaseAndIdNot(String correo,Long id);
 boolean existsByCedulaAndIdNot(String cedula,Long id);
 boolean existsByCorreoIgnoreCase(String correo);
 boolean existsByCedula(String cedula);
 long countByEstadoIgnoreCaseAndRol_CodigoAndRol_EstadoIgnoreCase(String estado,String codigo,String estadoRol);
 @Query("select u from Usuario u where (:estado = '' or upper(u.estado)=:estado) and (:rol=0 or u.rol.idRol=:rol) and (lower(concat(concat(u.nombre,' '),u.apellido)) like lower(concat('%',:buscar,'%')) or lower(u.correo) like lower(concat('%',:buscar,'%')) or u.cedula like concat('%',:buscar,'%'))")
 Page<Usuario> buscar(@Param("buscar") String buscar,@Param("estado") String estado,@Param("rol") Long rol,Pageable pageable);
}

package snp.sipeip.sipeip2.dto.Usuario;
import java.time.LocalDateTime;
import snp.sipeip.sipeip2.model.Usuario.Usuario;
public record UsuarioResponse(Long id,String nombre,String apellido,String cedula,String correo,String estado,LocalDateTime fechaCreacion,LocalDateTime fechaActualizacion,RolResumen rol){
 public record RolResumen(Long idRol,String nombre,String codigo){}
 public static UsuarioResponse from(Usuario u){return new UsuarioResponse(u.getId(),u.getNombre(),u.getApellido(),u.getCedula(),u.getCorreo(),u.getEstado(),u.getFechaCreacion(),u.getFechaActualizacion(),new RolResumen(u.getRol().getIdRol(),u.getRol().getNombre(),u.getRol().getCodigo()));}
}

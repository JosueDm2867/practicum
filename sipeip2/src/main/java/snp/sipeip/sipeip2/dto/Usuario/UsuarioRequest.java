package snp.sipeip.sipeip2.dto.Usuario;
import jakarta.validation.constraints.*;
public record UsuarioRequest(
 @NotBlank @Size(max=150) String nombre,
 @NotBlank @Size(max=150) String apellido,
 @NotBlank @Pattern(regexp="[0-9]{10}") String cedula,
 @NotBlank @Email @Size(max=254) String correo,
 @Size(max=128) String password,
 @NotBlank String estado,
 @NotNull @Positive Long idRol,
 @Positive Long idUnidadOrganizacional
) { public UsuarioRequest(String nombre,String apellido,String cedula,String correo,String password,String estado,Long idRol){this(nombre,apellido,cedula,correo,password,estado,idRol,null);} @Override public String toString(){ return "UsuarioRequest[datos protegidos]"; } }

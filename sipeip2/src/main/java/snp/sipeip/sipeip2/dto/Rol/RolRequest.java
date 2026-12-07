package snp.sipeip.sipeip2.dto.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record RolRequest(@NotBlank @Size(max=150) String nombre,
                         @Size(max=500) String descripcion,
                         String estado) {}

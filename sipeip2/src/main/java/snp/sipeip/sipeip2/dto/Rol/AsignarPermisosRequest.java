package snp.sipeip.sipeip2.dto.Rol;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
public record AsignarPermisosRequest(@NotNull @Size(max=500) Set<@NotNull Long> idsPermisos) {}

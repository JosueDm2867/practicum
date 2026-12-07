package snp.sipeip.sipeip2.dto.Rol;
import snp.sipeip.sipeip2.model.Rol.Rol;
public record RolResponse(Long idRol, String codigo, String nombre, String descripcion, String estado) {
    public static RolResponse from(Rol r) {
        return new RolResponse(r.getIdRol(), r.getCodigo(), r.getNombre(), r.getDescripcion(), r.getEstado());
    }
}

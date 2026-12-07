package snp.sipeip.sipeip2.dto.Rol;
import snp.sipeip.sipeip2.model.Permiso.Permiso;
public record PermisoResponse(Long idPermiso, String codigo, String nombre, String modulo, String descripcion, String estado) {
    public static PermisoResponse from(Permiso p) {
        return new PermisoResponse(p.getIdPermiso(), p.getCodigo(), p.getNombre(), p.getModulo(), p.getDescripcion(), p.getEstado());
    }
}

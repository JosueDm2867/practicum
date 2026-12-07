package snp.sipeip.sipeip2.controller.Auth;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import snp.sipeip.sipeip2.model.Usuario.Usuario;
import snp.sipeip.sipeip2.model.Permiso.Permiso;
import java.util.Map;
@RestController
@RequestMapping("/api/auth")
public class SesionRestController {
    @GetMapping("/me") public Map<String,Object> me(@AuthenticationPrincipal Usuario usuario) {
        return Map.of("nombre",usuario.getNombre(),"id",usuario.getId(),"correo",usuario.getCorreo(),"rol",usuario.getRol().getNombre(),"codigoRol",usuario.getRol().getCodigo(),"permisos",usuario.getRol().getPermisos().stream().filter(Permiso::isActivo).map(Permiso::getCodigo).sorted().toList());
    }
}

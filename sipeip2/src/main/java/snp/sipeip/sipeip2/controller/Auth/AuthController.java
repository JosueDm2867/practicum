package snp.sipeip.sipeip2.controller.Auth;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import snp.sipeip.sipeip2.model.Auth.AuthRequest;
import snp.sipeip.sipeip2.model.Usuario.Usuario;
import snp.sipeip.sipeip2.repository.Usuario.UsuarioRepository;
import snp.sipeip.sipeip2.config.JwtUtil;
import java.util.Map;
@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
 private final UsuarioRepository repository;
 private final JwtUtil jwtUtil;
 private final PasswordEncoder encoder;
 @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request){Usuario u=repository.findByCorreo(request.getCorreo().trim()).orElse(null);if(u==null||!u.isEnabled()||!encoder.matches(request.getPassword(),u.getPassword()))return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("mensaje","Credenciales incorrectas o usuario inactivo"));return ResponseEntity.ok(Map.of("token",jwtUtil.generateToken(u.getCorreo(),u.getRol().getNombre())));}
}

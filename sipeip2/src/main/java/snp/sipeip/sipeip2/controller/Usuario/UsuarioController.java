package snp.sipeip.sipeip2.controller.Usuario;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.*;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;
import snp.sipeip.sipeip2.dto.Usuario.*;
import snp.sipeip.sipeip2.service.Usuario.UsuarioService;
import java.util.*;
@RestController @RequestMapping("/api/usuarios") @RequiredArgsConstructor
@PreAuthorize("isAuthenticated() and principal.rol.codigo == 'ADMIN'")
public class UsuarioController {
 private final UsuarioService service;
 public record EstadoRequest(String estado){}
 @GetMapping public List<UsuarioResponse> listar(){return service.listarTodos().stream().map(UsuarioResponse::from).toList();}
 @GetMapping("/paginado") public Page<UsuarioResponse> paginar(@RequestParam(defaultValue="") String buscar,@RequestParam(defaultValue="") String estado,@RequestParam(defaultValue="0") Long rol,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,@RequestParam(defaultValue="nombre") String sort,@RequestParam(defaultValue="asc") String dir){if(page<0||size<1||size>50||rol<0||!Set.of("nombre","apellido","correo","cedula","estado","fechaCreacion").contains(sort)||!Set.of("asc","desc").contains(dir))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Parámetros inválidos");return service.paginar(buscar,estado,rol,PageRequest.of(page,size,Sort.by(Sort.Direction.fromString(dir),sort).and(Sort.by("id"))));}
 @GetMapping("/{id}") public UsuarioResponse obtener(@PathVariable Long id){return UsuarioResponse.from(service.buscarPorId(id));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest req){return service.crear(req);}
 @PutMapping("/{id}") public UsuarioResponse actualizar(@PathVariable Long id,@Valid @RequestBody UsuarioRequest req){return service.actualizar(id,req);}
 @PatchMapping("/{id}/estado") public UsuarioResponse estado(@PathVariable Long id,@RequestBody EstadoRequest req){return service.cambiarEstado(id,req.estado());}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id){service.eliminar(id);}
}

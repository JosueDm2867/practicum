package snp.sipeip.sipeip2.controller.Entidad;
import snp.sipeip.sipeip2.model.Entidad.Entidad;
import snp.sipeip.sipeip2.service.Entidad.EntidadService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@RestController
@RequestMapping("/api/entidades")
public class EntidadRestController {
 private static final String ADMIN="isAuthenticated() and principal.rol.codigo == 'ADMIN'";
 private static final String LECTURA="isAuthenticated() and (principal.rol.codigo == 'ADMIN' or hasAuthority('ENTIDAD_CONSULTAR'))";
 private final EntidadService servicio;
 public EntidadRestController(EntidadService servicio){this.servicio=servicio;}
 @GetMapping @PreAuthorize(LECTURA) public List<Entidad> listarTodas(){return servicio.listarTodas();}
 @GetMapping("/paginado") @PreAuthorize(LECTURA)
 public Page<Entidad> paginado(@RequestParam(defaultValue="") String buscar,@RequestParam(defaultValue="") String estado,@RequestParam(defaultValue="") String subsector,@RequestParam(defaultValue="") String nivel,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,@RequestParam(defaultValue="nombre") String ordenar,@RequestParam(defaultValue="asc") String direccion){if(page<0||size<1||size>50||!Set.of("nombre","codigo","estado","fechaCreacion","fechaActualizacion").contains(ordenar)||!Set.of("asc","desc").contains(direccion))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Paginación inválida");return servicio.buscar(buscar,estado,subsector,nivel,PageRequest.of(page,size,Sort.by(Sort.Direction.fromString(direccion),ordenar).and(Sort.by("idEntidad"))));}
 @GetMapping("/{id}") @PreAuthorize(LECTURA) public Entidad obtenerPorId(@PathVariable Long id){return servicio.buscarPorId(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize(ADMIN) public Entidad crear(@RequestBody Entidad e){e.setIdEntidad(null);return servicio.guardar(e);}
 @PutMapping("/{id}") @PreAuthorize(ADMIN) public Entidad actualizar(@PathVariable Long id,@RequestBody Entidad e){e.setIdEntidad(id);return servicio.guardar(e);}
 public record EstadoRequest(String estado){}
 @PatchMapping("/{id}/estado") @PreAuthorize(ADMIN) public Entidad estado(@PathVariable Long id,@RequestBody EstadoRequest e){return servicio.cambiarEstado(id,e.estado());}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize(ADMIN) public void eliminar(@PathVariable Long id){servicio.eliminar(id);}
}

package snp.sipeip.sipeip2.controller.Clasificacion;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import snp.sipeip.sipeip2.service.Clasificacion.ClasificacionService;
import snp.sipeip.sipeip2.service.Clasificacion.ClasificacionService.*;
import java.util.List;
@RestController
@RequestMapping("/api/clasificacion")
public class ClasificacionController {
    private static final String ADMIN="isAuthenticated() and principal.rol.codigo == 'ADMIN'";
    private static final String LECTURA="isAuthenticated() and (principal.rol.codigo == 'ADMIN' or hasAuthority('CLASIFICACION_CONSULTAR') or hasAuthority('ENTIDAD_CONSULTAR'))";
    private final ClasificacionService service;
    public ClasificacionController(ClasificacionService service){this.service=service;}
    @GetMapping("/{tipo}") @PreAuthorize(LECTURA)
    public Pagina listar(@PathVariable String tipo,@RequestParam(defaultValue="") String buscar,@RequestParam(defaultValue="") String estado,@RequestParam(required=false) Long padreId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return service.listar(tipo,buscar,estado,padreId,page,size);}
    @GetMapping("/{tipo}/opciones") @PreAuthorize(LECTURA)
    public List<Registro> opciones(@PathVariable String tipo,@RequestParam(required=false) Long padreId,@RequestParam(defaultValue="true") boolean soloActivos){return service.opciones(tipo,padreId,soloActivos);}
    @GetMapping("/{tipo}/{id}") @PreAuthorize(LECTURA)
    public Registro obtener(@PathVariable String tipo,@PathVariable Long id){return service.obtener(tipo,id);}
    @PostMapping("/{tipo}") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize(ADMIN)
    public Registro crear(@PathVariable String tipo,@RequestBody Solicitud d){return service.guardar(tipo,null,d);}
    @PutMapping("/{tipo}/{id}") @PreAuthorize(ADMIN)
    public Registro editar(@PathVariable String tipo,@PathVariable Long id,@RequestBody Solicitud d){return service.guardar(tipo,id,d);}
    public record EstadoRequest(String estado){}
    @PatchMapping("/{tipo}/{id}/estado") @PreAuthorize(ADMIN)
    public Registro estado(@PathVariable String tipo,@PathVariable Long id,@RequestBody EstadoRequest d){return service.cambiarEstado(tipo,id,d.estado());}
}

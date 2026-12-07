package snp.sipeip.sipeip2.controller.Plan;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;
import snp.sipeip.sipeip2.service.Plan.PlanModuloService;
import java.util.Map;

@RestController
@RequestMapping("/api/planes")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('PLAN_CONSULTAR')")
public class PlanInstitucionalController {
 private final PlanModuloService service;
 // Lectura compatible con selectores antiguos. No expone borradores.
 @GetMapping public Object legado(Authentication a){return service.legado(a,null);}
 @GetMapping("/{id}") public Object legadoDetalle(Authentication a,@PathVariable("id") long id){return service.legado(a,id);}
 @GetMapping("/gestion/contexto") public Object contexto(Authentication a){return service.contexto(a);}
 @GetMapping("/gestion") public Object listar(Authentication a,@RequestParam(name="buscar",defaultValue="") String buscar,@RequestParam(name="estado",defaultValue="") String estado,@RequestParam(name="page",defaultValue="0") int page,@RequestParam(name="size",defaultValue="10") int size){return service.listar(a,buscar,estado,page,size);}
 @GetMapping("/gestion/opciones/{tipo}") @PreAuthorize("hasAuthority('PLAN_CONSULTAR') and (hasAuthority('PLAN_CREAR') or hasAuthority('PLAN_EDITAR'))") public Object opciones(Authentication a,@PathVariable("tipo") String tipo,@RequestParam(name="buscar",defaultValue="") String buscar,@RequestParam(name="page",defaultValue="0") int page,@RequestParam(name="size",defaultValue="10") int size){return service.opciones(a,tipo,buscar,page,size);}
 @GetMapping("/gestion/{id}") public Object detalle(Authentication a,@PathVariable("id") long id){return service.detalle(a,id);}
 @GetMapping("/gestion/{id}/historial") public Object historial(Authentication a,@PathVariable("id") long id,@RequestParam(name="page",defaultValue="0") int page,@RequestParam(name="size",defaultValue="10") int size){return service.historial(a,id,page,size);}
 @GetMapping("/gestion/{id}/estrategias") public Object estrategias(Authentication a,@PathVariable("id") long id,@RequestParam(name="page",defaultValue="0") int page,@RequestParam(name="size",defaultValue="10") int size){return service.estrategias(a,id,page,size);}
 @GetMapping("/gestion/{id}/alineaciones") public Object alineaciones(Authentication a,@PathVariable("id") long id,@RequestParam(name="page",defaultValue="0") int page,@RequestParam(name="size",defaultValue="10") int size){return service.alineaciones(a,id,page,size);}
 @GetMapping("/gestion/{id}/indicadores") public Object indicadores(Authentication a,@PathVariable("id") long id,@RequestParam(name="page",defaultValue="0") int page,@RequestParam(name="size",defaultValue="10") int size){return service.indicadores(a,id,page,size);}
 @PostMapping("/gestion") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAuthority('PLAN_CONSULTAR') and hasAuthority('PLAN_CREAR')") public Object crear(Authentication a,@RequestBody PlanModuloService.Datos d){return service.guardar(a,null,d);}
 @PutMapping("/gestion/{id}") @PreAuthorize("hasAuthority('PLAN_CONSULTAR') and hasAuthority('PLAN_EDITAR')") public Object editar(Authentication a,@PathVariable("id") long id,@RequestBody PlanModuloService.Datos d){return service.guardar(a,id,d);}
 public record Accion(String accion,String observacion) {}
 @PostMapping("/gestion/{id}/transicion") @ResponseStatus(HttpStatus.NO_CONTENT) public void transicion(Authentication a,@PathVariable("id") long id,@RequestBody Accion d){if(d==null||d.accion()==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Acción requerida");service.transicion(a,id,d.accion(),d.observacion());}
 @PostMapping("/gestion/{id}/version") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAuthority('PLAN_CONSULTAR') and hasAuthority('PLAN_VERSIONAR')") public Object versionar(Authentication a,@PathVariable("id") long id){return service.versionar(a,id);}
 @GetMapping(value="/gestion/{id}/exportar",produces="text/html;charset=UTF-8") @PreAuthorize("hasAuthority('PLAN_CONSULTAR') and hasAuthority('PLAN_EXPORTAR')") public ResponseEntity<String> exportar(Authentication a,@PathVariable("id") long id){return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=plan-"+id+".html").body(service.exportar(a,id));}
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<?> error(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("mensaje",e.getReason()==null?"Operación no disponible":e.getReason()));}
 @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<?> integridad(){return ResponseEntity.status(409).body(Map.of("mensaje","Código o versión duplicados, o relación inválida. Comprueba los datos."));}
}

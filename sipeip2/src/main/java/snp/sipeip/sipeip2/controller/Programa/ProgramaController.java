package snp.sipeip.sipeip2.controller.Programa;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;
import snp.sipeip.sipeip2.service.Programa.ProgramaModuloService;
import java.util.Map;
@RestController @RequestMapping("/api/programas") @RequiredArgsConstructor
@PreAuthorize("hasAuthority('PROGRAMA_CONSULTAR')")
public class ProgramaController {
 private final ProgramaModuloService s;
 @GetMapping public Object legado(Authentication a){return s.legado(a,null);}
 @GetMapping("/{id}") public Object legadoDetalle(Authentication a,@PathVariable("id") long id){return s.legado(a,id);}
 @GetMapping("/gestion/contexto") public Object contexto(Authentication a){return s.contexto(a);}
 @GetMapping("/gestion") public Object listar(Authentication a,@RequestParam(name="buscar",defaultValue="") String buscar,@RequestParam(name="estado",defaultValue="") String estado,@RequestParam(name="page",defaultValue="0") int page,@RequestParam(name="size",defaultValue="10") int size){return s.listar(a,buscar,estado,page,size);}
 @GetMapping("/gestion/opciones/{tipo}") public Object opciones(Authentication a,@PathVariable("tipo") String tipo,@RequestParam(name="plan",required=false) Long plan,@RequestParam(name="buscar",defaultValue="") String buscar,@RequestParam(name="page",defaultValue="0") int page,@RequestParam(name="size",defaultValue="10") int size){return s.opciones(a,tipo,plan,buscar,page,size);}
 @GetMapping("/gestion/{id}") public Object detalle(Authentication a,@PathVariable("id") long id){return s.detalle(a,id);}
 @GetMapping("/gestion/{id}/registros/{tipo}") public Object registros(Authentication a,@PathVariable("id") long id,@PathVariable("tipo") String tipo,@RequestParam(name="page",defaultValue="0") int page,@RequestParam(name="size",defaultValue="10") int size){return s.registros(a,id,tipo,page,size);}
 @PostMapping("/gestion") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAuthority('PROGRAMA_CONSULTAR') and hasAuthority('PROGRAMA_CREAR')") public Object crear(Authentication a,@RequestBody ProgramaModuloService.Datos d){return s.guardar(a,null,d);}
 @PutMapping("/gestion/{id}") @PreAuthorize("hasAuthority('PROGRAMA_CONSULTAR') and hasAuthority('PROGRAMA_EDITAR')") public Object editar(Authentication a,@PathVariable("id") long id,@RequestBody ProgramaModuloService.Datos d){return s.guardar(a,id,d);}
 @PutMapping("/gestion/{id}/vinculos/{tipo}/{ref}") @PreAuthorize("hasAuthority('PROGRAMA_CONSULTAR') and hasAuthority('PROGRAMA_ALINEAR')") public void vincular(Authentication a,@PathVariable("id") long id,@PathVariable("tipo") String tipo,@PathVariable("ref") long ref){s.vincular(a,id,tipo,ref,false);}
 @DeleteMapping("/gestion/{id}/vinculos/{tipo}/{ref}") @PreAuthorize("hasAuthority('PROGRAMA_CONSULTAR') and hasAuthority('PROGRAMA_ALINEAR')") public void quitar(Authentication a,@PathVariable("id") long id,@PathVariable("tipo") String tipo,@PathVariable("ref") long ref){s.vincular(a,id,tipo,ref,true);}
 @PostMapping("/gestion/{id}/indicadores") @PreAuthorize("hasAuthority('PROGRAMA_CONSULTAR') and hasAuthority('PROGRAMA_EDITAR')") public void indicador(Authentication a,@PathVariable("id") long id,@RequestBody ProgramaModuloService.Indicador d){s.indicador(a,id,null,d);}
 @PutMapping("/gestion/{id}/indicadores/{ref}") @PreAuthorize("hasAuthority('PROGRAMA_CONSULTAR') and hasAuthority('PROGRAMA_EDITAR')") public void editarIndicador(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref,@RequestBody ProgramaModuloService.Indicador d){s.indicador(a,id,ref,d);}
 @DeleteMapping("/gestion/{id}/indicadores/{ref}") @PreAuthorize("hasAuthority('PROGRAMA_CONSULTAR') and hasAuthority('PROGRAMA_EDITAR')") public void quitarIndicador(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref){s.indicador(a,id,ref,null);}
 public record Accion(String accion,String observacion){}
 @PostMapping("/gestion/{id}/transicion") public void transicion(Authentication a,@PathVariable("id") long id,@RequestBody Accion d){if(d.accion()==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Acción requerida");s.transicion(a,id,d.accion(),d.observacion());}
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<Map<String,String>> error(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("mensaje",e.getReason()==null?"Operación no permitida":e.getReason()));}
 @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<Map<String,String>> integridad(){return ResponseEntity.status(409).body(Map.of("mensaje","Código duplicado o datos incompatibles con las restricciones"));}
}

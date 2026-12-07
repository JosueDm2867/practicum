package snp.sipeip.sipeip2.controller.Objetivos;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import snp.sipeip.sipeip2.service.Objetivos.OeiModuloService;
@RestController @RequiredArgsConstructor
@RequestMapping("/api/objetivos-estrategicos")
@PreAuthorize("hasAuthority('OEI_CONSULTAR')")
public class ObjetivoEstrategicoController {
 private final OeiModuloService s;
 @GetMapping public Object legado(Authentication a){return s.legado(a);}
 @GetMapping("/paginado") public Object listar(Authentication a,@RequestParam(name="buscar",defaultValue="") String buscar,@RequestParam(name="estado",defaultValue="") String estado,@RequestParam(name="page",defaultValue="0") int page,@RequestParam(name="size",defaultValue="10") int size){return s.listar(a,buscar,estado,page,size);}
 @GetMapping("/unidades") public Object unidades(Authentication a,@RequestParam(name="buscar",defaultValue="") String buscar,@RequestParam(name="page",defaultValue="0") int page){return s.unidades(a,buscar,page);}
 @GetMapping("/{id}") public Object detalle(Authentication a,@PathVariable("id") long id){return s.detalle(a,id);}
 @PostMapping @PreAuthorize("hasAuthority('OEI_CONSULTAR') and hasAuthority('OEI_CREAR')") public Object crear(Authentication a,@RequestBody OeiModuloService.Datos d){return s.guardar(a,null,d);}
 @PutMapping("/{id}") @PreAuthorize("hasAuthority('OEI_CONSULTAR') and hasAuthority('OEI_EDITAR')") public Object editar(Authentication a,@PathVariable("id") long id,@RequestBody OeiModuloService.Datos d){return s.guardar(a,id,d);}
 @PostMapping("/{id}/alineaciones/{tipo}/{ref}") @PreAuthorize("hasAuthority('OEI_CONSULTAR') and hasAuthority('OEI_ALINEAR')") public void alinear(Authentication a,@PathVariable("id") long id,@PathVariable("tipo") String tipo,@PathVariable("ref") long ref){s.alinear(a,id,tipo,ref,false);}
 @DeleteMapping("/{id}/alineaciones/{tipo}/{ref}") @PreAuthorize("hasAuthority('OEI_CONSULTAR') and hasAuthority('OEI_ALINEAR')") public void quitar(Authentication a,@PathVariable("id") long id,@PathVariable("tipo") String tipo,@PathVariable("ref") long ref){s.alinear(a,id,tipo,ref,true);}
 @PostMapping("/{id}/indicadores") @PreAuthorize("hasAuthority('OEI_CONSULTAR') and hasAuthority('OEI_INDICADOR')") public void indicador(Authentication a,@PathVariable("id") long id,@RequestBody OeiModuloService.Indicador d){s.indicador(a,id,null,d,false);}
 @PutMapping("/{id}/indicadores/{ind}") @PreAuthorize("hasAuthority('OEI_CONSULTAR') and hasAuthority('OEI_INDICADOR')") public void editarIndicador(Authentication a,@PathVariable("id") long id,@PathVariable("ind") long ind,@RequestBody OeiModuloService.Indicador d){s.indicador(a,id,ind,d,false);}
 @DeleteMapping("/{id}/indicadores/{ind}") @PreAuthorize("hasAuthority('OEI_CONSULTAR') and hasAuthority('OEI_INDICADOR')") public void quitarIndicador(Authentication a,@PathVariable("id") long id,@PathVariable("ind") long ind){s.indicador(a,id,ind,null,true);}
 @PostMapping("/{id}/flujo/{accion}") public void flujo(Authentication a,@PathVariable("id") long id,@PathVariable("accion") String accion,@RequestBody Map<String,String> d){s.transicion(a,id,accion,d.get("observacion"));}
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<?> error(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("mensaje",e.getReason()==null?"Operación rechazada":e.getReason()));}
 @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<?> conflicto(){return ResponseEntity.status(409).body(Map.of("mensaje","Código duplicado o relación inválida"));}
}

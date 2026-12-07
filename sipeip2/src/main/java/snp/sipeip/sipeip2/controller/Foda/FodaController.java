package snp.sipeip.sipeip2.controller.Foda;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import snp.sipeip.sipeip2.service.Foda.FodaModuloService;

@RestController
@RequestMapping("/api/foda")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('FODA_CONSULTAR')")
public class FodaController {
 private final FodaModuloService s;
 @GetMapping public Object listar(Authentication a,@RequestParam(name="buscar",defaultValue="") String q,@RequestParam(name="estado",defaultValue="") String estado,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.listar(a,q,estado,p,z);}
 @GetMapping("/{id}") public Object detalle(Authentication a,@PathVariable("id") long id){return s.detalle(a,id);}
 @PostMapping @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_CREAR')") @ResponseStatus(HttpStatus.CREATED) public Object crear(Authentication a,@RequestBody FodaModuloService.Diagnostico d){return s.guardar(a,null,d);}
 @PutMapping("/{id}") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_EDITAR')") public Object editar(Authentication a,@PathVariable("id") long id,@RequestBody FodaModuloService.Diagnostico d){return s.guardar(a,id,d);}
 @GetMapping("/{id}/factores") public Object factores(Authentication a,@PathVariable("id") long id,@RequestParam(name="tipo",defaultValue="") String tipo,@RequestParam(name="buscar",defaultValue="") String q,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.factores(a,id,tipo,q,p,z);}
 @PostMapping("/{id}/factores") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_CREAR')") public void crearFactor(Authentication a,@PathVariable("id") long id,@RequestBody FodaModuloService.Factor f){s.guardarFactor(a,id,null,f);}
 @PutMapping("/{id}/factores/{ref}") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_EDITAR')") public void editarFactor(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref,@RequestBody FodaModuloService.Factor f){s.guardarFactor(a,id,ref,f);}
 @DeleteMapping("/{id}/factores/{ref}") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_EDITAR')") public void quitarFactor(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref){s.quitarFactor(a,id,ref);}
 @GetMapping("/{id}/matrices") public Object matrices(Authentication a,@PathVariable("id") long id){return s.matrices(a,id);}
 @PostMapping("/{id}/calcular") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_CALCULAR')") public Object calcular(Authentication a,@PathVariable("id") long id){return s.matrices(a,id);}
 @GetMapping("/{id}/estrategias") public Object estrategias(Authentication a,@PathVariable("id") long id,@RequestParam(name="tipo",defaultValue="") String tipo,@RequestParam(name="buscar",defaultValue="") String q,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.estrategias(a,id,tipo,q,p,z);}
 @GetMapping("/{id}/estrategias/{ref}") public Object estrategia(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref){return s.detalleEstrategia(a,id,ref);}
 @PostMapping("/{id}/estrategias") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_ESTRATEGIA')") public Object crearEstrategia(Authentication a,@PathVariable("id") long id,@RequestBody FodaModuloService.Estrategia e){return s.guardarEstrategia(a,id,null,e);}
 @PutMapping("/{id}/estrategias/{ref}") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_ESTRATEGIA')") public Object editarEstrategia(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref,@RequestBody FodaModuloService.Estrategia e){return s.guardarEstrategia(a,id,ref,e);}
 @DeleteMapping("/{id}/estrategias/{ref}") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_ESTRATEGIA')") public void quitarEstrategia(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref){s.quitarEstrategia(a,id,ref);}
 @GetMapping("/{id}/oei") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('OEI_CONSULTAR')") public Object oei(Authentication a,@PathVariable("id") long id,@RequestParam(name="buscar",defaultValue="") String q,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.oei(a,id,q,p,z);}
 @PostMapping("/{id}/estrategias/{ref}/oei/{objetivo}") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_ALINEAR') and hasAuthority('OEI_CONSULTAR')") public void alinear(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref,@PathVariable("objetivo") long o){s.alinear(a,id,ref,o,false);}
 @DeleteMapping("/{id}/estrategias/{ref}/oei/{objetivo}") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_ALINEAR') and hasAuthority('OEI_CONSULTAR')") public void desalinear(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref,@PathVariable("objetivo") long o){s.alinear(a,id,ref,o,true);}
 @GetMapping("/{id}/sin-usar") public Object sinUsar(Authentication a,@PathVariable("id") long id,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.sinUsar(a,id,p,z);}
 @PostMapping("/{id}/finalizar") @PreAuthorize("hasAuthority('FODA_CONSULTAR') and hasAuthority('FODA_EDITAR') and hasAuthority('FODA_CALCULAR') and hasAuthority('FODA_ESTRATEGIA') and hasAuthority('FODA_ALINEAR')") public void finalizar(Authentication a,@PathVariable("id") long id){s.finalizar(a,id);}
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<?> error(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).body(Map.of("mensaje",e.getReason()==null?"Operación rechazada":e.getReason()));}
 @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<?> conflicto(){return ResponseEntity.status(409).body(Map.of("mensaje","Código duplicado, factor utilizado por una estrategia o relación inválida"));}
}

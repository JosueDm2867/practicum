package snp.sipeip.sipeip2.controller.Presupuesto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import snp.sipeip.sipeip2.service.Presupuesto.PresupuestoModuloService;
@RestController @RequestMapping("/api/presupuesto") @RequiredArgsConstructor
@PreAuthorize("hasAuthority('PRESUPUESTO_CONSULTAR')")
public class PresupuestoController {
 private final PresupuestoModuloService s;
 @GetMapping public Object antiguos(Authentication a){return s.historicos(a,null);}
 @GetMapping("/{id}") public Object antiguo(Authentication a,@PathVariable("id") long id){return s.historicos(a,id);}
 @GetMapping("/gestion") public Object lista(Authentication a,@RequestParam(name="buscar",defaultValue="") String q,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.listar(a,q,p,z);}
 @GetMapping("/gestion/proyectos") public Object proyectos(Authentication a,@RequestParam(name="buscar",defaultValue="") String q,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.proyectos(a,q,p,z);}
 @GetMapping("/gestion/{id}") public Object detalle(Authentication a,@PathVariable("id") long id){return s.detalle(a,id);}
 @PostMapping("/gestion") @PreAuthorize("hasAuthority('PRESUPUESTO_CONSULTAR') and hasAuthority('PRESUPUESTO_CREAR')") public Object crear(Authentication a,@RequestBody PresupuestoModuloService.Datos d){return s.guardar(a,null,d);}
 @PutMapping("/gestion/{id}") @PreAuthorize("hasAuthority('PRESUPUESTO_CONSULTAR') and hasAuthority('PRESUPUESTO_EDITAR')") public Object editar(Authentication a,@PathVariable("id") long id,@RequestBody PresupuestoModuloService.Datos d){return s.guardar(a,id,d);}
 @GetMapping("/gestion/{id}/{tipo}") public Object registros(Authentication a,@PathVariable("id") long id,@PathVariable("tipo") String t,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.registros(a,id,t,p,z);}
 @GetMapping("/gestion/{id}/resumen/{tipo}") public Object resumen(Authentication a,@PathVariable("id") long id,@PathVariable("tipo") String t,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.resumen(a,id,t,p,z);}
 @PostMapping("/gestion/{id}/partidas") @PreAuthorize("hasAuthority('PRESUPUESTO_CONSULTAR') and hasAuthority('PRESUPUESTO_EDITAR')") public void crearPartida(Authentication a,@PathVariable("id") long id,@RequestBody PresupuestoModuloService.Partida d){s.partida(a,id,null,d);}
 @PutMapping("/gestion/{id}/partidas/{ref}") @PreAuthorize("hasAuthority('PRESUPUESTO_CONSULTAR') and hasAuthority('PRESUPUESTO_EDITAR')") public void editarPartida(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref,@RequestBody PresupuestoModuloService.Partida d){s.partida(a,id,ref,d);}
 @DeleteMapping("/gestion/{id}/partidas/{ref}") @PreAuthorize("hasAuthority('PRESUPUESTO_CONSULTAR') and hasAuthority('PRESUPUESTO_EDITAR')") public void quitar(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref){s.quitar(a,id,ref);}
 @GetMapping("/gestion/{id}/control/{tipo}") public Object control(Authentication a,@PathVariable("id") long id,@PathVariable("tipo") String t,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.control(a,id,t,p,z);}
 @PostMapping("/gestion/{id}/flujo") public void flujo(Authentication a,@PathVariable("id") long id,@RequestBody PresupuestoModuloService.Accion d){s.flujo(a,id,d);}
 @PostMapping("/gestion/{id}/reformas") public void reforma(Authentication a,@PathVariable("id") long id,@RequestBody PresupuestoModuloService.Reforma d){s.reforma(a,id,d);}
 @PostMapping("/gestion/{id}/reformas/{ref}") public void resolver(Authentication a,@PathVariable("id") long id,@PathVariable("ref") long ref,@RequestBody PresupuestoModuloService.Accion d){s.resolver(a,id,ref,d);}
 @PostMapping("/gestion/{id}/movimientos") public void ejecutar(Authentication a,@PathVariable("id") long id,@RequestBody PresupuestoModuloService.Movimiento d){s.ejecutar(a,id,d);}
}

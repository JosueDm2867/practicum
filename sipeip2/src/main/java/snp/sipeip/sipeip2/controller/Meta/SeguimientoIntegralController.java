package snp.sipeip.sipeip2.controller.Meta;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import snp.sipeip.sipeip2.service.Meta.SeguimientoIntegralService;

@RestController
@RequestMapping("/api/seguimiento/integral")
@RequiredArgsConstructor
public class SeguimientoIntegralController {
    private final SeguimientoIntegralService s;
    @GetMapping("/resumen") public Object resumen(Authentication a,@RequestParam("anio") int y){return s.resumen(a,y);}
    @GetMapping("/resultados") public Object resultados(Authentication a,@RequestParam("anio") int y,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.resultados(a,y,p,z);}
    @GetMapping("/proyectos") public Object proyectos(Authentication a,@RequestParam("anio") int y,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.proyectos(a,y,p,z);}
    @GetMapping("/responsables") public Object responsables(Authentication a,@RequestParam(name="buscar",defaultValue="") String q,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.responsables(a,q,p,z);}
    @GetMapping("/acciones") public Object acciones(Authentication a,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.acciones(a,p,z);}
    @PostMapping("/acciones") public void crear(Authentication a,@RequestBody SeguimientoIntegralService.Nueva d){s.crear(a,d);}
    @PostMapping("/acciones/{id}") public void cambiar(Authentication a,@PathVariable("id") long id,@RequestBody SeguimientoIntegralService.Cambio d){s.cambiar(a,id,d);}
    @GetMapping("/acciones/{id}/historial") public Object historial(Authentication a,@PathVariable("id") long id,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.historial(a,id,p,z);}
}

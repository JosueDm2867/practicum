package snp.sipeip.sipeip2.controller.Reporte;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import snp.sipeip.sipeip2.service.Reporte.ReportesService;
@RestController
@RequestMapping("/api/reportes/gestion")
public class ReportesController {
    private final ReportesService service;
    public ReportesController(ReportesService service){this.service=service;}
    @GetMapping("/catalogo") public Object catalogo(Authentication a){return service.catalogo(a);}
    @GetMapping("/{tipo}") public Object pagina(Authentication a,@PathVariable("tipo") String tipo,@RequestParam(name="page",defaultValue="0") int page,@RequestParam(name="size",defaultValue="10") int size){return service.pagina(a,tipo,page,size);}
    @GetMapping("/{tipo}/exportar") public ResponseEntity<byte[]> exportar(Authentication a,@PathVariable("tipo") String tipo,@RequestParam("formato") String formato){byte[] bytes=service.exportar(a,tipo,formato);return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename="+tipo+"."+formato).header(HttpHeaders.CACHE_CONTROL,"no-store").contentType(MediaType.parseMediaType(formato.equals("pdf")?"application/pdf":"text/csv;charset=UTF-8")).body(bytes);}
}

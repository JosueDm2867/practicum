package snp.sipeip.sipeip2.controller.Meta;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;
import snp.sipeip.sipeip2.service.Meta.SeguimientoService;

@RestController
@RequestMapping("/api/seguimiento")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('SEGUIMIENTO_CONSULTAR')")
public class SeguimientoController {
    private final SeguimientoService s;
    @GetMapping public Object metas(Authentication a,@RequestParam(name="tipo",defaultValue="") String tipo,@RequestParam(name="buscar",defaultValue="") String q,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.metas(a,tipo,q,p,z);}
    @PostMapping public Object crear(Authentication a,@RequestBody SeguimientoService.Avance d){return s.guardar(a,null,d);}
    @GetMapping("/{id}") public Object detalle(Authentication a,@PathVariable("id") long id){return s.detalle(a,id);}
    @PutMapping("/{id}") public Object editar(Authentication a,@PathVariable("id") long id,@RequestBody SeguimientoService.Avance d){return s.guardar(a,id,d);}
    @PostMapping("/{id}/accion") public void accion(Authentication a,@PathVariable("id") long id,@RequestBody SeguimientoService.Accion d){s.transicion(a,id,d);}
    @GetMapping("/{id}/registros/{tipo}") public Object registros(Authentication a,@PathVariable("id") long id,@PathVariable("tipo") String t,@RequestParam(name="page",defaultValue="0") int p,@RequestParam(name="size",defaultValue="10") int z){return s.registros(a,id,t,p,z);}
    @PostMapping(value="/{id}/evidencias",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public void evidencia(Authentication a,@PathVariable("id") long id,@RequestParam("archivo") MultipartFile f)throws java.io.IOException{s.evidencia(a,id,f);}
    @GetMapping("/{id}/evidencias/{doc}") public ResponseEntity<byte[]> descargar(Authentication a,@PathVariable("id") long id,@PathVariable("doc") long doc){var r=s.descargar(a,id,doc);return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename((String)r.get("nombre")).build().toString()).header("X-Content-Type-Options","nosniff").body((byte[])r.get("contenido"));}
}

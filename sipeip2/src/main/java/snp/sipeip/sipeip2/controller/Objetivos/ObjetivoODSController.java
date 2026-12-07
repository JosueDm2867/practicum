package snp.sipeip.sipeip2.controller.Objetivos;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import snp.sipeip.sipeip2.model.Objetivos.ObjetivoDesarrolloSostenible;
import snp.sipeip.sipeip2.repository.Objetivos.ObjetivoDesarrolloSostenibleRepository;
import java.util.List;
@RestController @RequestMapping("/api/objetivos-ods") @RequiredArgsConstructor
@PreAuthorize("hasAuthority('ODS_CONSULTAR')")
public class ObjetivoODSController {
 private final ObjetivoDesarrolloSostenibleRepository repository;
 @GetMapping public List<ObjetivoDesarrolloSostenible> listar(){return repository.findByEstado("ACTIVO");}
 @GetMapping("/{id}") public ResponseEntity<ObjetivoDesarrolloSostenible> obtenerPorId(@PathVariable("id") Long id){return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());}
}

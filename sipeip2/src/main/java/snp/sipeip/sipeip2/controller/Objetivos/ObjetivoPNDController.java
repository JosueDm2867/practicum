package snp.sipeip.sipeip2.controller.Objetivos;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import snp.sipeip.sipeip2.model.Objetivos.ObjetivoPlanNacionalDesarrollo;
import snp.sipeip.sipeip2.service.Objetivos.ObjetivoPNDService;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/objetivos-pnd")
@RequiredArgsConstructor
public class ObjetivoPNDController {

    private final ObjetivoPNDService service;


    @PreAuthorize("hasAuthority('PND_CONSULTAR')")
    @GetMapping
    public ResponseEntity<List<ObjetivoPlanNacionalDesarrollo>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @PreAuthorize("hasAuthority('PND_CONSULTAR')")
    @GetMapping("/{id}")
    public ResponseEntity<ObjetivoPlanNacionalDesarrollo> obtenerPorId(@PathVariable Long id) {
        return service.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}

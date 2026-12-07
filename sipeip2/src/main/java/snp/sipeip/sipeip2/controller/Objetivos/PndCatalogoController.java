package snp.sipeip.sipeip2.controller.Objetivos;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;

import snp.sipeip.sipeip2.service.Objetivos.PndCatalogoService;

@RestController
@RequestMapping("/api/pnd")
@RequiredArgsConstructor
public class PndCatalogoController {

    private final PndCatalogoService s;

    @GetMapping("/{nivel}")
    @PreAuthorize("hasAuthority('PND_CONSULTAR')")
    public Object listar(
            @PathVariable("nivel") String nivel,
            @RequestParam(name = "buscar", defaultValue = "") String buscar,
            @RequestParam(name = "estado", defaultValue = "") String estado,
            @RequestParam(name = "padre", required = false) Long padre,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        return s.listar(nivel, buscar, estado, padre, page, size);
    }

    @GetMapping("/{nivel}/{id}")
    @PreAuthorize("hasAuthority('PND_CONSULTAR')")
    public Object obtener(
            @PathVariable("nivel") String nivel,
            @PathVariable("id") long id
    ) {
        return s.obtener(nivel, id);
    }

    @PostMapping("/{nivel}")
    @PreAuthorize("hasAuthority('PND_CONSULTAR') and hasAuthority('PND_CREAR')")
    @ResponseStatus(HttpStatus.CREATED)
    public Object crear(
            @PathVariable("nivel") String nivel,
            @RequestBody PndCatalogoService.Datos d
    ) {
        return s.guardar(nivel, null, d);
    }

    @PutMapping("/{nivel}/{id}")
    @PreAuthorize("hasAuthority('PND_CONSULTAR') and hasAuthority('PND_EDITAR')")
    public Object editar(
            @PathVariable("nivel") String nivel,
            @PathVariable("id") long id,
            @RequestBody PndCatalogoService.Datos d
    ) {
        return s.guardar(nivel, id, d);
    }

    @PatchMapping("/{nivel}/{id}/estado")
    @PreAuthorize("hasAuthority('PND_CONSULTAR') and hasAuthority('PND_DESACTIVAR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void estado(
            @PathVariable("nivel") String nivel,
            @PathVariable("id") long id,
            @RequestBody Map<String, String> d
    ) {
        s.estado(nivel, id, d.getOrDefault("estado", ""));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> error(ResponseStatusException e) {
        return ResponseEntity
                .status(e.getStatusCode())
                .body(Map.of("mensaje", e.getReason()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> duplicado() {
        return ResponseEntity.status(409)
                .body(Map.of(
                    "mensaje",
                    "Código duplicado o relación inválida"
                ));
    }
}
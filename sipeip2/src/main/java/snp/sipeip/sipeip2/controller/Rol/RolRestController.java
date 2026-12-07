package snp.sipeip.sipeip2.controller.Rol;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;
import snp.sipeip.sipeip2.dto.Rol.*;
import snp.sipeip.sipeip2.service.Rol.RolService;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated() and principal.rol.codigo == 'ADMIN'")
public class RolRestController {
    private final RolService rolService;
    @GetMapping public List<RolResponse> listarTodos() { return rolService.listarTodos(); }
    @GetMapping("/paginado") public Map<String,Object> listarPaginado(@RequestParam(defaultValue="") String buscar,@RequestParam(defaultValue="") String estado,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size) {
        if(page<0 || size<1 || size>50) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Paginación inválida");
        Page<RolResponse> p=rolService.listarPaginado(buscar,estado,PageRequest.of(page,size,Sort.by("nombre").ascending().and(Sort.by("idRol"))));
        return Map.of("content",p.getContent(),"number",p.getNumber(),"size",p.getSize(),"totalElements",p.getTotalElements(),"totalPages",p.getTotalPages());
    }
    @GetMapping("/{id}") public RolResponse obtenerPorId(@PathVariable Long id) { return rolService.obtenerPorId(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public RolResponse guardar(@Valid @RequestBody RolRequest req) { return rolService.crear(req); }
    @PutMapping("/{id}") public RolResponse actualizar(@PathVariable Long id,@Valid @RequestBody RolRequest req) { return rolService.actualizar(id,req); }
    @PatchMapping("/{id}/estado") public RolResponse estado(@PathVariable Long id,@Valid @RequestBody EstadoRolRequest req) { return rolService.cambiarEstado(id,req.estado()); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id) { rolService.eliminar(id); }
    @GetMapping("/{id}/permisos") public List<PermisoResponse> permisos(@PathVariable Long id) { return rolService.obtenerPermisos(id); }
    @PutMapping("/{id}/permisos") public List<PermisoResponse> permisos(@PathVariable Long id,@Valid @RequestBody AsignarPermisosRequest req) { return rolService.asignarPermisos(id,req); }
}

package snp.sipeip.sipeip2.controller.Permiso;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import snp.sipeip.sipeip2.dto.Rol.PermisoResponse;
import snp.sipeip.sipeip2.model.Permiso.Permiso;
import snp.sipeip.sipeip2.repository.Permiso.PermisoRepository;
import java.util.Map;
@RestController
@RequestMapping("/api/permisos")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated() and principal.rol.codigo == 'ADMIN'")
public class PermisoRestController {
    private final PermisoRepository repository;
    @GetMapping public Map<String,Object> listar(@RequestParam(defaultValue="") String modulo,@RequestParam(defaultValue="") String buscar,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size) {
        if(page<0 || size<1 || size>50) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Paginación inválida");
        Pageable pageable=PageRequest.of(page,size,Sort.by("modulo","nombre","idPermiso"));
        // Una especificación de búsqueda única evita filtrar después de paginar.
        Page<PermisoResponse> p=repository.buscar(modulo.trim(),buscar.trim(),pageable).map(PermisoResponse::from);
        return Map.of("content",p.getContent(),"number",p.getNumber(),"size",p.getSize(),"totalElements",p.getTotalElements(),"totalPages",p.getTotalPages());
    }
}

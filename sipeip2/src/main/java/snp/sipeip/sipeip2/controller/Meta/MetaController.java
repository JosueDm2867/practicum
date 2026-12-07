package snp.sipeip.sipeip2.controller.Meta;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;
import snp.sipeip.sipeip2.service.Meta.SeguimientoService;

@RestController
@RequestMapping("/api/metas")
@RequiredArgsConstructor
public class MetaController {
    private final SeguimientoService s;
    @GetMapping @PreAuthorize("hasAuthority('META_CONSULTAR')")
    public Object antiguos(Authentication a){return s.historicos(a,null);}
    @GetMapping("/{id}") @PreAuthorize("hasAuthority('META_CONSULTAR')")
    public Object antiguo(Authentication a,@PathVariable("id") long id){return s.historicos(a,id);}
}

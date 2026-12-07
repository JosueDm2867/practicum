package snp.sipeip.sipeip2.controller.UnidadOrganizacional;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.*;
import snp.sipeip.sipeip2.model.UnidadOrganizacional.UnidadOrganizacional;
import snp.sipeip.sipeip2.service.UnidadOrganizacional.UnidadOrganizacionalService;
import java.util.*;
@RestController
@RequestMapping("/api/unidades")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated() and principal.rol.codigo == 'ADMIN'")
public class UnidadOrganizacionalController {
    private final UnidadOrganizacionalService service;
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;
    public record Candidato(Long id,String nombre,String codigo){}
    @GetMapping("/responsables") public Page<Candidato> responsables(@RequestParam(required=false) Long unidad,@RequestParam(defaultValue="") String buscar,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="5") int size){
        if(page<0||size<1||size>50)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Paginación inválida");
        String filtro=" FROM usuarios u JOIN roles r ON r.id_rol=u.id_rol WHERE upper(u.estado)='ACTIVO' AND upper(r.estado)='ACTIVO' AND (u.id_unidad_organizacional IS NULL OR u.id_unidad_organizacional=?) AND lower(concat_ws(' ',u.nombre,u.apellido,u.correo)) LIKE ?";
        String q="%"+buscar.toLowerCase(Locale.ROOT)+"%";
        long total=jdbc.queryForObject("SELECT count(*)"+filtro,Long.class,unidad,q);
        var filas=jdbc.query("SELECT u.id,concat_ws(' ',u.nombre,u.apellido),u.correo"+filtro+" ORDER BY u.nombre,u.apellido,u.id LIMIT ? OFFSET ?",(rs,n)->new Candidato(rs.getLong(1),rs.getString(2),rs.getString(3)),unidad,q,size,(long)page*size);
        return new PageImpl<>(filas,PageRequest.of(page,size),total);
    }
    @GetMapping("/vinculo-usuario/{id}") public Map<String,Object> vinculo(@PathVariable Long id){
        var filas=jdbc.queryForList("SELECT x.id_unidad_organizacional AS id, x.nombre, x.codigo FROM usuarios u JOIN unidad_organizacional x ON x.id_unidad_organizacional=u.id_unidad_organizacional WHERE u.id=?",id);
        return filas.isEmpty()?Map.of():filas.get(0);
    }
    @GetMapping public List<UnidadOrganizacional> listar(){return service.listar();}
    @GetMapping("/paginado") public Page<UnidadOrganizacional> paginado(@RequestParam(required=false) Long entidad,
        @RequestParam(defaultValue="") String buscar,@RequestParam(defaultValue="") String estado,
        @RequestParam(defaultValue="-1") Long padre,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){
        if(page<0||size<1||size>50||padre< -1||!Set.of("","ACTIVO","INACTIVO").contains(estado))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Filtros inválidos");
        return service.buscar(entidad,buscar,estado,padre,PageRequest.of(page,size,Sort.by("nombre","idUnidadOrganizacional")));
    }
    @GetMapping("/{id}") public UnidadOrganizacional obtener(@PathVariable Long id){return service.buscarPorId(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Unidad no encontrada"));}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public UnidadOrganizacional crear(@RequestBody UnidadOrganizacional u){u.setIdUnidadOrganizacional(null);return service.guardar(u);}
    @PutMapping("/{id}") public UnidadOrganizacional actualizar(@PathVariable Long id,@RequestBody UnidadOrganizacional u){u.setIdUnidadOrganizacional(id);return service.guardar(u);}
    public record EstadoRequest(String estado){}
    @PatchMapping("/{id}/estado") public UnidadOrganizacional estado(@PathVariable Long id,@RequestBody EstadoRequest e){return service.cambiarEstado(id,e.estado());}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id){service.eliminar(id);}
}

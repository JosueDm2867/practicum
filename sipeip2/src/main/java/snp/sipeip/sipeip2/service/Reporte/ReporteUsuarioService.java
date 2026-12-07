package snp.sipeip.sipeip2.service.Reporte;
import java.io.ByteArrayInputStream;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Service
public class ReporteUsuarioService {
    private final JdbcTemplate db;
    public ReporteUsuarioService(JdbcTemplate db){this.db=db;}
    public ByteArrayInputStream generarReporte(){
        var a=SecurityContextHolder.getContext().getAuthentication();
        if(!ReportesService.admin(a))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Solo administrador");
        for(String p:new String[]{"REPORTE_CONSULTAR","REPORTE_GENERAR","REPORTE_EXPORTAR"})ReportesService.exigir(a,p);
        var rows=db.queryForList("SELECT u.id,u.nombre,u.apellido,u.correo,r.nombre rol,u.estado FROM usuarios u LEFT JOIN roles r ON r.id_rol=u.id_rol ORDER BY u.id LIMIT 5001");
        if(rows.size()>5000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Demasiados registros");
        return new ByteArrayInputStream(ReportesService.pdf("Usuarios",rows));
    }
}

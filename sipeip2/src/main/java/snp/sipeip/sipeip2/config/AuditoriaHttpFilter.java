package snp.sipeip.sipeip2.config;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;
import org.slf4j.LoggerFactory;
public class AuditoriaHttpFilter extends OncePerRequestFilter {
    private final JdbcTemplate db;
    public AuditoriaHttpFilter(JdbcTemplate db){this.db=db;}
    @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
        String path=req.getServletPath(),method=req.getMethod();
        if(!path.startsWith("/api/")||method.equals("OPTIONS")){chain.doFilter(req,res);return;}
        boolean error=false;
        try{chain.doFilter(req,res);}catch(IOException|ServletException|RuntimeException ex){error=true;throw ex;}
        finally{
            int status=error?500:res.getStatus();
            if(!method.equals("GET")||status>=400||path.startsWith("/api/reportes/")){
                try{
                    var auth=SecurityContextHolder.getContext().getAuthentication();
                    Long usuario=null,entidad=null;String rol=null;
                    if(auth!=null&&auth.isAuthenticated()&&!(auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken)){
                        var rows=db.queryForList("SELECT u.id,r.codigo rol,e.id entidad FROM usuarios u LEFT JOIN roles r ON r.id_rol=u.id_rol LEFT JOIN unidad_organizacional x ON x.id_unidad_organizacional=u.id_unidad_organizacional LEFT JOIN entidad e ON e.id_entidad=x.id_entidad WHERE u.correo=?",auth.getName());
                        if(rows.size()==1){var r=rows.get(0);usuario=((Number)r.get("id")).longValue();rol=(String)r.get("rol");if(r.get("entidad")!=null)entidad=((Number)r.get("entidad")).longValue();}
                    }
                    // Solo patrones de rutas definidos por el servidor; nunca cuerpos, query strings ni cabeceras.
                    String modulo=path.split("/",-1).length>2?path.split("/",-1)[2]:"api";
                    if(!java.util.Set.of("auth","usuarios","roles","permisos","entidades","unidades","pnd","ods","oei","foda","planes","programas","proyectos","presupuesto","metas","seguimiento","reportes","actividades","sectores","subsectores","macrosectores").contains(modulo))modulo="otro";
                    Object pattern=req.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
                    String ruta=pattern==null?"/api/"+modulo:pattern.toString();if(ruta.length()>300)ruta=ruta.substring(0,300);
                    String resultado=status>=500?"ERROR":status>=400?"RECHAZADO":"EXITOSO";
                    db.update("INSERT INTO auditoria_evento(usuario,entidad,rol,modulo,metodo,ruta,estado_http,ip,resultado) VALUES (?,?,?,?,?,?,?,?,?)",usuario,entidad,rol,modulo,method,ruta,status,req.getRemoteAddr(),resultado);
                }catch(Exception ex){LoggerFactory.getLogger(AuditoriaHttpFilter.class).error("No se pudo persistir evento de auditoría",ex);}
            }
        }
    }
}

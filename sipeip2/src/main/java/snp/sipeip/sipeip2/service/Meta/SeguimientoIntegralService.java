package snp.sipeip.sipeip2.service.Meta;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SeguimientoIntegralService {
    private final JdbcTemplate db;
    record Actor(long id,long entidad) {}
    public record Nueva(Long seguimiento,Long responsable,LocalDate plazo,String descripcion) {}
    public record Cambio(String accion,String observacion) {}
    private void exigir(boolean ok,String msg){if(!ok)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,msg);}
    private void permiso(Authentication a,String p){if(a==null||!a.isAuthenticated()||a.getAuthorities().stream().noneMatch(x->x.getAuthority().equals(p)))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Sin permiso");}
    private static final String USUARIOS="FROM usuarios u JOIN roles r ON r.id_rol=u.id_rol JOIN unidad_organizacional x ON x.id_unidad_organizacional=u.id_unidad_organizacional JOIN entidad e ON e.id_entidad=x.id_entidad WHERE u.estado='ACTIVO' AND r.estado='ACTIVO' AND x.estado='ACTIVO' AND e.estado='ACTIVO'";
    private Map<String,Object> una(String sql,Object... args){var l=db.queryForList(sql,args);if(l.size()!=1)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no disponible");return l.get(0);}
    private long n(Map<String,Object> r,String k){return ((Number)r.get(k)).longValue();}
    private Actor actor(Authentication a){permiso(a,"SEGUIMIENTO_CONSULTAR");var r=una("SELECT u.id,e.id entidad "+USUARIOS+" AND u.correo=?",a.getName());return new Actor(n(r,"id"),n(r,"entidad"));}
    private LocalDate hoy(){return LocalDate.now(ZoneId.of("America/Guayaquil"));}
    private String texto(String s,boolean obligatorio){s=s==null?"":s.trim();exigir(s.length()<=4000&&(!obligatorio||!s.isEmpty()),"Texto inválido");return s;}
    private Object pagina(String select,String from,String orden,int p,int z,Object... args){p=Math.max(0,p);z=Math.max(1,Math.min(50,z));long total=db.queryForObject("SELECT count(*) "+from,Long.class,args);var par=new ArrayList<Object>(Arrays.asList(args));par.add(z);par.add((long)p*z);return Map.of("content",db.queryForList(select+" "+from+" ORDER BY "+orden+" LIMIT ? OFFSET ?",par.toArray()),"totalElements",total,"totalPages",(total+z-1)/z);}
    private static final String METAS="FROM seguimiento_objetivo v LEFT JOIN seguimiento_cumplimiento s ON s.tipo=v.tipo AND s.indicador=v.indicador AND s.anio=v.anio AND s.entidad=v.entidad WHERE v.entidad=? AND v.anio=?";
    public Object resumen(Authentication a,int anio){var u=actor(a);return db.queryForList("SELECT v.tipo,count(*) AS programados,count(s.cumplimiento) AS evaluados,count(*) FILTER(WHERE s.cumplimiento>=80) satisfactorios,count(*) FILTER(WHERE s.cumplimiento>=70 AND s.cumplimiento<80) riesgo,count(*) FILTER(WHERE s.cumplimiento<70) criticos,count(*)-count(s.cumplimiento) sin_evaluacion "+METAS+" GROUP BY v.tipo ORDER BY v.tipo",u.entidad(),anio);}
    public Object resultados(Authentication a,int anio,int p,int z){var u=actor(a);return pagina("SELECT v.*,s.id reporte,s.estado,s.cumplimiento,CASE WHEN s.estado='VALIDADO' THEN s.resultado END resultado",METAS,"v.tipo,v.indicador",p,z,u.entidad(),anio);}
    public Object proyectos(Authentication a,int anio,int p,int z){var u=actor(a);permiso(a,"PRESUPUESTO_CONSULTAR");String from="FROM proyecto_inversion p LEFT JOIN seguimiento_financiero_anual f ON f.id_proyecto=p.id_proyecto AND f.anio=? LEFT JOIN LATERAL (SELECT count(*) FILTER(WHERE m.meta>0) programados,count(s.cumplimiento) FILTER(WHERE m.meta>0) evaluados,sum(i.peso) FILTER(WHERE m.meta>0) peso_total,sum(i.peso*s.cumplimiento) FILTER(WHERE m.meta>0) ponderado FROM proyecto_indicador i JOIN proyecto_marco k ON k.id=i.id_marco AND k.id_proyecto=i.id_proyecto JOIN proyecto_indicador_meta m ON m.id_indicador=i.id AND m.id_proyecto=i.id_proyecto LEFT JOIN seguimiento_cumplimiento s ON s.tipo='PROYECTO' AND s.indicador=i.id AND s.anio=m.anio AND s.entidad=p.id_entidad WHERE i.id_proyecto=p.id_proyecto AND k.nivel='PROPOSITO' AND m.anio=f.anio) x ON true WHERE p.id_entidad=? AND p.estado_flujo='VALIDADO' AND f.id_proyecto IS NOT NULL";
        return pagina("SELECT p.id_proyecto,p.codigo,p.nombre,f.*,x.programados,x.evaluados,CASE WHEN x.programados>0 AND x.programados=x.evaluados AND x.peso_total>0 THEN x.ponderado/x.peso_total END fisico,f.devengado*100/NULLIF(f.codificado,0) financiero",from,"p.nombre,p.id_proyecto",p,z,anio,u.entidad());}
    public Object responsables(Authentication a,String q,int p,int z){var u=actor(a);permiso(a,"SEGUIMIENTO_CORRECTIVA");return pagina("SELECT u.id,u.nombre,u.apellido",USUARIOS+" AND e.id=? AND (coalesce(u.nombre,'')||' '||coalesce(u.apellido,'')) ILIKE ?","u.id",p,z,u.entidad(),"%"+q+"%");}
    public Object acciones(Authentication a,int p,int z){var u=actor(a);return pagina("SELECT c.*,s.nombre indicador,s.instrumento,s.anio,coalesce(u.nombre,'')||' '||coalesce(u.apellido,'') responsable_nombre,(c.responsable=a.actor) propia,(c.creador<>a.actor AND c.responsable<>a.actor AND c.ejecutor<>a.actor) verificable,(c.plazo < (now() AT TIME ZONE 'America/Guayaquil')::date AND c.estado<>'CERRADA') vencida","FROM seguimiento_accion_correctiva c JOIN seguimiento_meta s ON s.id=c.id_seguimiento JOIN usuarios u ON u.id=c.responsable CROSS JOIN (SELECT CAST(? AS bigint) actor) a WHERE s.entidad=?","c.id DESC",p,z,u.id(),u.entidad());}
    private void log(Actor u,long id,String accion,String obs){db.update("INSERT INTO seguimiento_accion_historial(id_accion,usuario,accion,observacion) VALUES (?,?,?,?)",id,u.id(),accion,obs);}
    @Transactional public void crear(Authentication a,Nueva d){var u=actor(a);permiso(a,"SEGUIMIENTO_CORRECTIVA");exigir(d!=null&&d.seguimiento()!=null&&d.responsable()!=null&&d.plazo()!=null&&!d.plazo().isBefore(hoy()),"Datos o plazo inválidos");una("SELECT id FROM seguimiento_cumplimiento WHERE id=? AND entidad=? AND cumplimiento<100",d.seguimiento(),u.entidad());una("SELECT u.id "+USUARIOS+" AND u.id=? AND e.id=?",d.responsable(),u.entidad());String desc=texto(d.descripcion(),true);long id=db.queryForObject("INSERT INTO seguimiento_accion_correctiva(id_seguimiento,responsable,plazo,descripcion,creador) VALUES (?,?,?,?,?) RETURNING id",Long.class,d.seguimiento(),d.responsable(),d.plazo(),desc,u.id());log(u,id,"CREAR",desc);}
    private Map<String,Object> accion(Actor u,long id,boolean lock){return una("SELECT c.* FROM seguimiento_accion_correctiva c JOIN seguimiento_meta s ON s.id=c.id_seguimiento WHERE c.id=? AND s.entidad=?"+(lock?" FOR UPDATE OF c":""),id,u.entidad());}
    @Transactional public void cambiar(Authentication a,long id,Cambio d){var u=actor(a);var r=accion(u,id,true);exigir(d!=null&&d.accion()!=null,"Acción requerida");String obs=texto(d.observacion(),true), estado=(String)r.get("estado"),destino;
        switch(d.accion()){
            case "INICIAR" -> {permiso(a,"SEGUIMIENTO_CORRECTIVA");exigir(n(r,"responsable")==u.id()&&estado.equals("PENDIENTE"),"Acción no permitida");destino="EN_PROCESO";}
            case "PRESENTAR" -> {permiso(a,"SEGUIMIENTO_CORRECTIVA");exigir(n(r,"responsable")==u.id()&&estado.equals("EN_PROCESO"),"Acción no permitida");destino="EN_VERIFICACION";db.update("UPDATE seguimiento_accion_correctiva SET ejecutor=?,resultado=? WHERE id=?",u.id(),obs,id);}
            case "CERRAR","DEVOLVER" -> {permiso(a,"SEGUIMIENTO_CORRECTIVA_VERIFICAR");exigir(estado.equals("EN_VERIFICACION")&&n(r,"responsable")!=u.id()&&n(r,"creador")!=u.id()&&n(r,"ejecutor")!=u.id(),"Verificación independiente requerida");destino=d.accion().equals("CERRAR")?"CERRADA":"EN_PROCESO";db.update("UPDATE seguimiento_accion_correctiva SET verificador=? WHERE id=?",u.id(),id);}
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Acción inválida");
        }
        db.update("UPDATE seguimiento_accion_correctiva SET estado=? WHERE id=?",destino,id);log(u,id,d.accion(),obs);
    }
    public Object historial(Authentication a,long id,int p,int z){var u=actor(a);accion(u,id,false);return pagina("SELECT *","FROM seguimiento_accion_historial WHERE id_accion=?","id DESC",p,z,id);}
}

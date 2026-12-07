package snp.sipeip.sipeip2.service.Meta;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class SeguimientoService {
    private final JdbcTemplate db;
    record Actor(long id, long entidad) {}
    public record Avance(String tipo, Long indicador, Integer anio, BigDecimal resultado, String metodo, String justificacion) {}
    public record Accion(String accion, String observacion) {}
    private void exigir(boolean ok, String mensaje) {
        if (!ok) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
    private Map<String,Object> una(String sql, Object... args) {
        var rows = db.queryForList(sql,args);
        if(rows.size()!=1) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro no disponible");
        return rows.get(0);
    }
    private long num(Map<String,Object> r,String k){ return ((Number)r.get(k)).longValue(); }
    private Actor actor(Authentication a){
        return actor(a,"SEGUIMIENTO_CONSULTAR");
    }
    private Actor actor(Authentication a,String requerido){
        if(a==null || !a.isAuthenticated()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if(a.getAuthorities().stream().noneMatch(x->x.getAuthority().equals(requerido))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Sin permiso de consulta");
        var r= db.queryForList("SELECT u.id,e.id AS entidad FROM usuarios u JOIN roles r ON r.id_rol=u.id_rol JOIN unidad_organizacional x ON x.id_unidad_organizacional=u.id_unidad_organizacional JOIN entidad e ON e.id_entidad=x.id_entidad WHERE u.correo=? AND u.estado='ACTIVO' AND r.estado='ACTIVO' AND x.estado='ACTIVO' AND e.estado='ACTIVO'",a.getName());
        if(r.size()!=1) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Usuario sin institución activa");
        return new Actor(num(r.get(0),"id"),num(r.get(0),"entidad"));
    }
    private void permiso(Authentication a,String p){
        if(a==null||!a.isAuthenticated()||a.getAuthorities().stream().noneMatch(x->x.getAuthority().equals("SEGUIMIENTO_"+p))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Sin permiso");
    }
    private Object pag(String select,String from,String order,int p,int z,Object... args){
        p=Math.max(0,p); z=Math.max(1,Math.min(50,z));
        long total=db.queryForObject("SELECT count(*) "+from,Long.class,args);
        var params=new ArrayList<Object>(Arrays.asList(args)); params.add(z); params.add((long)p*z);
        return Map.of("content",db.queryForList(select+" "+from+" ORDER BY "+order+" LIMIT ? OFFSET ?",params.toArray()),"totalElements",total,"totalPages",(total+z-1)/z);
    }
    public Object metas(Authentication a,String tipo,String buscar,int page,int size){
        var u=actor(a); String q="%"+buscar+"%";
        return pag("SELECT v.*,s.id AS reporte,s.estado,s.resultado AS reportado,CASE WHEN s.estado='VALIDADO' THEN s.resultado END AS validado",
            "FROM seguimiento_objetivo v LEFT JOIN seguimiento_meta s ON s.tipo=v.tipo AND s.indicador=v.indicador AND s.anio=v.anio AND s.entidad=v.entidad WHERE v.entidad=? AND (?='' OR v.tipo=?) AND (v.nombre ILIKE ? OR v.instrumento ILIKE ?)","v.anio DESC,v.tipo,v.indicador",page,size,u.entidad(),tipo,tipo,q,q);
    }
    private Map<String,Object> fila(Actor a,long id,boolean lock){return una("SELECT * FROM seguimiento_meta WHERE id=? AND entidad=?"+(lock?" FOR UPDATE":""),id,a.entidad());}
    private Map<String,Object> origen(Actor a,String tipo,long indicador,int anio){return una("SELECT * FROM seguimiento_objetivo WHERE entidad=? AND tipo=? AND indicador=? AND anio=?",a.entidad(),tipo,indicador,anio);}
    private void vigente(Actor a,Map<String,Object> r){var v=origen(a,(String)r.get("tipo"),num(r,"indicador"),(int)num(r,"anio")); exigir(bd(v,"objetivo").compareTo(bd(r,"objetivo"))==0&&bd(v,"linea_base").compareTo(bd(r,"linea_base"))==0,"La programación de origen cambió; requiere regularización");}
    private void editable(Map<String,Object> r){exigir(Set.of("BORRADOR","OBSERVADO").contains(r.get("estado")),"Reporte de solo lectura");}
    private String texto(String s){s=s==null?"":s.trim();exigir(s.length()<=4000,"Texto demasiado largo");return s;}
    private BigDecimal bd(Map<String,Object> r,String k){return (BigDecimal)r.get(k);}
    private BigDecimal cumplimiento(Map<String,Object> r){
        BigDecimal meta=bd(r,"objetivo"),base=bd(r,"linea_base"),real=bd(r,"resultado"),n,d;
        switch((String)r.get("metodo")){
            case "ASCENDENTE_DIRECTO" -> {n=real;d=meta;}
            case "ASCENDENTE_BASE" -> {n=real.subtract(base);d=meta.subtract(base);}
            case "DESCENDENTE_BASE" -> {n=base.subtract(real);d=base.subtract(meta);}
            default -> {return null;}
        }
        return d.signum()>0?n.multiply(BigDecimal.valueOf(100)).divide(d,4,RoundingMode.HALF_UP):null;
    }
    private void log(Actor a,long id,String accion,String obs){db.update("INSERT INTO seguimiento_revision(id_seguimiento,usuario,accion,observacion) VALUES (?,?,?,?)",id,a.id(),accion,obs);}
    @Transactional
    public Object guardar(Authentication a,Long id,Avance d){
        permiso(a,id==null?"REGISTRAR_AVANCE":"EDITAR");var u=actor(a);
        exigir(d!=null&&d.resultado()!=null&&d.resultado().signum()>=0&&d.resultado().scale()<=4&&d.resultado().precision()-d.resultado().scale()<=14,"Resultado inválido");
        exigir(d.metodo()!=null&&Set.of("ASCENDENTE_DIRECTO","ASCENDENTE_BASE","DESCENDENTE_BASE").contains(d.metodo()),"Método inválido");
        String obs=texto(d.justificacion()); Map<String,Object> r;
        if(id==null){
            exigir(d.tipo()!=null&&d.indicador()!=null&&d.anio()!=null&&d.anio()<=LocalDate.now(ZoneId.of("America/Guayaquil")).getYear(),"Seleccione un período no futuro");
            r=origen(u,d.tipo(),d.indicador(),d.anio());
        }else{r=fila(u,id,true);editable(r);vigente(u,r);}
        // Las metas anuales de proyecto son aditivas: no usar la línea base acumulada.
        exigir(!"PROYECTO".equals(r.get("tipo"))||"ASCENDENTE_DIRECTO".equals(d.metodo()),"Proyecto: use resultado anual aditivo");
        
        // Una meta cero se conserva pero no es evaluable mediante cociente directo.
        if(id==null){
            Long nuevo=db.query("INSERT INTO seguimiento_meta(tipo,indicador,anio,entidad,objetivo,linea_base,nombre,unidad,instrumento,resultado,metodo,justificacion,creador) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?) ON CONFLICT(tipo,indicador,anio) DO NOTHING RETURNING id",rs->rs.next()?rs.getLong(1):null,d.tipo(),d.indicador(),d.anio(),u.entidad(),r.get("objetivo"),r.get("linea_base"),r.get("nombre"),r.get("unidad"),r.get("instrumento"),d.resultado(),d.metodo(),obs,u.id());
            if(nuevo==null)throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe reporte para esa meta");id=nuevo;
        }else db.update("UPDATE seguimiento_meta SET resultado=?,metodo=?,justificacion=? WHERE id=?",d.resultado(),d.metodo(),obs,id);
        log(u,id,"GUARDAR",obs);return Map.of("id",id);
    }
    public Object detalle(Authentication a,long id){var u=actor(a);var r=new LinkedHashMap<>(fila(u,id,false));var c=cumplimiento(r);r.put("cumplimiento",c);r.put("semaforo",!"VALIDADO".equals(r.get("estado"))||c==null?"SIN_EVALUACION":c.compareTo(BigDecimal.valueOf(80))>=0?"SATISFACTORIO":c.compareTo(BigDecimal.valueOf(70))>=0?"RIESGO":"CRITICO");return r;}
    private boolean distinto(Actor a,Map<String,Object> r,String k){return r.get(k)==null||num(r,k)!=a.id();}
    @Transactional
    public void transicion(Authentication a,long id,Accion d){
        var u=actor(a);var r=fila(u,id,true);vigente(u,r);exigir(d!=null&&d.accion()!=null,"Acción requerida");String obs=texto(d.observacion());String estado=(String)r.get("estado"),destino;
        boolean independiente=distinto(u,r,"creador")&&distinto(u,r,"remitente")&&db.queryForObject("SELECT count(*) FROM seguimiento_revision WHERE id_seguimiento=? AND usuario=? AND accion IN ('GUARDAR','ENVIAR','EVIDENCIA')",Long.class,id,u.id())==0;
        switch(d.accion()){
            case "ENVIAR" -> {permiso(a,"ENVIAR");editable(r);exigir(num(r,"anio")<LocalDate.now(ZoneId.of("America/Guayaquil")).getYear(),"El año debe haber finalizado");exigir(db.queryForObject("SELECT count(*) FROM seguimiento_evidencia WHERE id_seguimiento=?",Long.class,id)>0,"Adjunte evidencia PDF");var c=cumplimiento(r);exigir((c!=null&&c.compareTo(BigDecimal.valueOf(100))>=0)||!((String)r.get("justificacion")).isBlank(),"Justifique el incumplimiento o meta no evaluable");destino="EN_REVISION";db.update("UPDATE seguimiento_meta SET remitente=?,revisor=NULL,validador=NULL WHERE id=?",u.id(),id);}
            case "REVISAR" -> {permiso(a,"REVISAR");exigir(estado.equals("EN_REVISION")&&independiente,"Revisión no permitida");destino="REVISADO";db.update("UPDATE seguimiento_meta SET revisor=? WHERE id=?",u.id(),id);}
            case "VALIDAR" -> {permiso(a,"VALIDAR");exigir(estado.equals("REVISADO")&&independiente&&distinto(u,r,"revisor")&&r.get("revisor")!=null,"Validación no permitida");destino="VALIDADO";db.update("UPDATE seguimiento_meta SET validador=? WHERE id=?",u.id(),id);}
            case "OBSERVAR" -> {permiso(a,"OBSERVAR");exigir(independiente&&Set.of("EN_REVISION","REVISADO").contains(estado)&&!obs.isBlank(),"Observación no permitida");permiso(a,estado.equals("EN_REVISION")?"REVISAR":"VALIDAR");destino="OBSERVADO";}
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Acción inválida");
        }
        db.update("UPDATE seguimiento_meta SET estado=? WHERE id=?",destino,id);log(u,id,d.accion(),obs);
    }
    @Transactional
    public void evidencia(Authentication a,long id,MultipartFile f) throws java.io.IOException {
        permiso(a,"EVIDENCIA");var u=actor(a);editable(fila(u,id,true));exigir(f!=null&&f.getSize()>=5&&f.getSize()<=5242880,"PDF máximo 5 MiB");byte[] b=f.getBytes();exigir(new String(b,0,5,java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-"),"Archivo no PDF");String n=f.getOriginalFilename();n=n==null?"evidencia.pdf":n.replaceAll("[^a-zA-Z0-9._-]","_");if(n.length()>180)n=n.substring(0,180);db.update("INSERT INTO seguimiento_evidencia(id_seguimiento,nombre,contenido,usuario) VALUES (?,?,?,?)",id,n,b,u.id());log(u,id,"EVIDENCIA",n);
    }
    public Object registros(Authentication a,long id,String tipo,int p,int z){var u=actor(a);fila(u,id,false);return switch(tipo){case "evidencias"->pag("SELECT id,nombre,fecha,usuario","FROM seguimiento_evidencia WHERE id_seguimiento=?","id DESC",p,z,id);case "historial"->pag("SELECT h.id,h.accion,h.observacion,h.fecha,concat_ws(' ',u.nombre,u.apellido) AS usuario","FROM seguimiento_revision h JOIN usuarios u ON u.id=h.usuario WHERE h.id_seguimiento=?","h.id DESC",p,z,id);default->throw new ResponseStatusException(HttpStatus.BAD_REQUEST);};}
    public Map<String,Object> descargar(Authentication a,long id,long doc){var u=actor(a);fila(u,id,false);return una("SELECT nombre,contenido FROM seguimiento_evidencia WHERE id_seguimiento=? AND id=?",id,doc);}
    public Object historicos(Authentication a,Long id){var u=actor(a,"META_CONSULTAR");String sql="SELECT m.id_meta AS \"idMeta\",m.descripcion,m.estado,m.unidad_medida AS \"unidadMedida\",m.valor_inicial AS \"valorInicial\",m.valor_objetivo AS \"valorObjetivo\",m.id_proyecto,m.id_plan_institucional FROM meta m LEFT JOIN proyecto_inversion p ON p.id_proyecto=m.id_proyecto LEFT JOIN plan_institucional l ON l.id_plan_institucional=m.id_plan_institucional WHERE (p.id_entidad=? OR l.id_entidad=?) AND (m.id_proyecto IS NULL OR p.id_entidad=?) AND (m.id_plan_institucional IS NULL OR l.id_entidad=?)";return id==null?db.queryForList(sql+" ORDER BY m.id_meta",u.entidad(),u.entidad(),u.entidad(),u.entidad()):una(sql+" AND m.id_meta=?",u.entidad(),u.entidad(),u.entidad(),u.entidad(),id);}
}

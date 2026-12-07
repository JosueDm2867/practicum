package snp.sipeip.sipeip2.service.Foda;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FodaModuloService {
    private final JdbcTemplate db;
    public record Diagnostico(String codigo, String nombre, Integer inicio, Integer fin) {}
    public record Factor(String tipo, String codigo, String nombre, BigDecimal peso, Integer calificacion) {}
    public record Estrategia(String tipo, String codigo, String nombre, String descripcion, List<Long> factores) {}
    private record Actor(long id, long entidad) {}
    private static final Set<String> TIPOS = Set.of("F","D","O","A");
    private static final Set<String> CRUCES = Set.of("FO","DO","FA","DA");
    private static final BigDecimal UNO = new BigDecimal("1.00"), TOL = new BigDecimal("0.01");

    private ResponseStatusException error(HttpStatus status,String mensaje){return new ResponseStatusException(status,mensaje);}
    private void exigir(boolean ok,String mensaje){if(!ok)throw error(HttpStatus.BAD_REQUEST,mensaje);}
    private String texto(String s,int max){exigir(s!=null&&!s.isBlank()&&s.trim().length()<=max,"Complete los campos obligatorios (máximo "+max+" caracteres)");return s.trim();}
    private long num(Map<String,Object> r,String k){return ((Number)r.get(k)).longValue();}
    private Actor actor(Authentication a){
        if(a==null||!a.isAuthenticated())throw error(HttpStatus.UNAUTHORIZED,"Autenticación requerida");
        var rows=db.queryForList("SELECT u.id,x.id_entidad FROM usuarios u JOIN roles r ON r.id_rol=u.id_rol JOIN unidad_organizacional x ON x.id_unidad_organizacional=u.id_unidad_organizacional JOIN entidad e ON e.id_entidad=x.id_entidad WHERE u.correo=? AND u.estado='ACTIVO' AND r.estado='ACTIVO' AND x.estado='ACTIVO' AND e.estado='ACTIVO'",a.getName());
        if(rows.size()!=1)throw error(HttpStatus.FORBIDDEN,"Asigne una unidad y una institución activas al usuario");
        return new Actor(num(rows.get(0),"id"),num(rows.get(0),"id_entidad"));
    }
    private Map<String,Object> diagnostico(long id,Actor a,boolean lock){
        var rows=db.queryForList("SELECT * FROM foda_diagnostico WHERE id=? AND id_entidad=?"+(lock?" FOR UPDATE":""),id,a.entidad());
        if(rows.isEmpty())throw error(HttpStatus.NOT_FOUND,"Diagnóstico no disponible");return rows.get(0);
    }
    private void editable(long id,Actor a){if(!"BORRADOR".equals(diagnostico(id,a,true).get("estado")))throw error(HttpStatus.CONFLICT,"El diagnóstico finalizado es de solo lectura");}
    private void tocar(long id){db.update("UPDATE foda_diagnostico SET fecha_actualizacion=now() WHERE id=?",id);}
    private Map<String,Object> pagina(String consulta,String where,String orden,int page,int size,Object... args){
        page=Math.max(0,page);size=Math.min(50,Math.max(1,size));
        long total=db.queryForObject("SELECT count(*) FROM "+consulta+where,Long.class,args);
        var params=new ArrayList<Object>(Arrays.asList(args));params.add(size);params.add((long)page*size);
        return Map.of("content",db.queryForList("SELECT t.* FROM "+consulta+where+orden+" LIMIT ? OFFSET ?",params.toArray()),"totalElements",total,"totalPages",(total+size-1)/size);
    }
    private String patron(String q){return "%"+q.trim().toLowerCase(Locale.ROOT)+"%";}
    public Object listar(Authentication a,String q,String estado,int page,int size){
        var u=actor(a);return pagina("foda_diagnostico t"," WHERE id_entidad=? AND (?='' OR estado=?) AND (lower(codigo) LIKE ? OR lower(nombre) LIKE ?)"," ORDER BY id DESC",page,size,u.entidad(),estado,estado,patron(q),patron(q));
    }
    public Object detalle(Authentication a,long id){var u=actor(a);var d=diagnostico(id,u,false);return Map.of("diagnostico",d,"entidad",db.queryForObject("SELECT nombre FROM entidad WHERE id_entidad=?",String.class,u.entidad()));}
    @Transactional public Object guardar(Authentication a,Long id,Diagnostico d){
        var u=actor(a);String c=texto(d.codigo(),50),n=texto(d.nombre(),255);
        exigir(d.inicio()!=null&&d.fin()!=null&&d.inicio()>=1900&&d.fin()<=2200&&d.fin()>=d.inicio(),"Vigencia inválida");
        if(id==null)id=db.queryForObject("INSERT INTO foda_diagnostico(id_entidad,codigo,nombre,inicio,fin,creador) VALUES (?,?,?,?,?,?) RETURNING id",Long.class,u.entidad(),c,n,d.inicio(),d.fin(),u.id());
        else {editable(id,u);db.update("UPDATE foda_diagnostico SET codigo=?,nombre=?,inicio=?,fin=?,fecha_actualizacion=now() WHERE id=?",c,n,d.inicio(),d.fin(),id);}
        return Map.of("id",id);
    }
    public Object factores(Authentication a,long id,String tipo,String q,int page,int size){
        diagnostico(id,actor(a),false);exigir(tipo.isEmpty()||TIPOS.contains(tipo)||Set.of("MEFI","MEFE").contains(tipo),"Tipo inválido");
        String filtro=switch(tipo){case "MEFI"->" AND tipo IN ('F','D')";case "MEFE"->" AND tipo IN ('O','A')";default->" AND (?='' OR tipo=?)";};
        var args=new ArrayList<Object>(List.of(id,patron(q),patron(q)));if(!Set.of("MEFI","MEFE").contains(tipo)){args.add(tipo);args.add(tipo);}
        return pagina("foda_factor t"," WHERE id_diagnostico=? AND (lower(codigo) LIKE ? OR lower(nombre) LIKE ?)"+filtro," ORDER BY tipo,codigo,id",page,size,args.toArray());
    }
    @Transactional public void guardarFactor(Authentication a,long id,Long ref,Factor f){
        editable(id,actor(a));exigir(f.tipo()!=null&&TIPOS.contains(f.tipo()),"Tipo de factor inválido");
        String c=texto(f.codigo(),50),n=texto(f.nombre(),255);
        exigir(f.peso()!=null&&f.peso().compareTo(TOL)>=0&&f.peso().compareTo(UNO)<=0&&f.peso().stripTrailingZeros().scale()<=2,"Peso entre 0.01 y 1.00 (máximo dos decimales)");
        exigir(f.calificacion()!=null&&f.calificacion()>=1&&f.calificacion()<=4,"Calificación entre 1 y 4");
        exigir(!"F".equals(f.tipo())||f.calificacion()>=3,"Fortaleza: calificación 3 o 4");exigir(!"D".equals(f.tipo())||f.calificacion()<=2,"Debilidad: calificación 1 o 2");
        if(ref==null)db.update("INSERT INTO foda_factor(id_diagnostico,tipo,codigo,nombre,peso,calificacion) VALUES (?,?,?,?,?,?)",id,f.tipo(),c,n,f.peso(),f.calificacion());
        else {var old=db.queryForList("SELECT tipo FROM foda_factor WHERE id=? AND id_diagnostico=?",ref,id);exigir(!old.isEmpty(),"Factor no disponible");
            if(!f.tipo().equals(old.get(0).get("tipo")))exigir(db.queryForObject("SELECT count(*) FROM foda_estrategia_factor WHERE id_factor=?",Long.class,ref)==0,"Retire las vinculaciones antes de cambiar el tipo");
            db.update("UPDATE foda_factor SET tipo=?,codigo=?,nombre=?,peso=?,calificacion=? WHERE id=? AND id_diagnostico=?",f.tipo(),c,n,f.peso(),f.calificacion(),ref,id);
        }tocar(id);
    }
    @Transactional public void quitarFactor(Authentication a,long id,long ref){editable(id,actor(a));exigir(db.update("DELETE FROM foda_factor WHERE id_diagnostico=? AND id=?",id,ref)==1,"Factor no disponible");tocar(id);}
    private Map<String,Object> matriz(long id,boolean interna){
        var r=db.queryForMap("SELECT count(*) AS cantidad,coalesce(sum(peso),0) AS pesos,coalesce(sum(peso*calificacion),0) AS resultado FROM foda_factor WHERE id_diagnostico=? AND tipo IN (?,?)",id,interna?"F":"O",interna?"D":"A");
        BigDecimal pesos=(BigDecimal)r.get("pesos"),resultado=(BigDecimal)r.get("resultado");boolean valida=num(r,"cantidad")>0&&pesos.subtract(UNO).abs().compareTo(TOL)<=0;
        int cmp=resultado.compareTo(new BigDecimal("2.50"));
        r.put("valida",valida);r.put("interpretacion",!valida?"Ponderación incompleta o inválida":cmp==0?"Intermedia":interna?(cmp>0?"Posición interna fuerte":"Posición interna débil"):(cmp>0?"Respuesta externa superior al promedio":"Respuesta externa inferior al promedio"));return r;
    }
    public Object matrices(Authentication a,long id){diagnostico(id,actor(a),false);return Map.of("mefi",matriz(id,true),"mefe",matriz(id,false));}
    public Object estrategias(Authentication a,long id,String tipo,String q,int page,int size){diagnostico(id,actor(a),false);return pagina("foda_estrategia t"," WHERE id_diagnostico=? AND (?='' OR tipo=?) AND (lower(codigo) LIKE ? OR lower(nombre) LIKE ?)"," ORDER BY tipo,codigo,id",page,size,id,tipo,tipo,patron(q),patron(q));}
    private Map<String,Object> estrategia(long id,long ref){var rows=db.queryForList("SELECT * FROM foda_estrategia WHERE id=? AND id_diagnostico=?",ref,id);if(rows.isEmpty())throw error(HttpStatus.NOT_FOUND,"Estrategia no disponible");return rows.get(0);}
    public Object detalleEstrategia(Authentication a,long id,long ref){diagnostico(id,actor(a),false);return Map.of("estrategia",estrategia(id,ref),"factores",db.queryForList("SELECT f.id,f.codigo,f.nombre,f.tipo FROM foda_factor f JOIN foda_estrategia_factor l ON l.id_factor=f.id WHERE l.id_estrategia=? ORDER BY f.tipo,f.codigo",ref),"oei",db.queryForList("SELECT o.id_objetivo AS id,o.codigo,o.nombre,o.estado FROM objetivo_estrategico o JOIN foda_estrategia_oei l ON l.id_objetivo=o.id_objetivo WHERE l.id_estrategia=? ORDER BY o.codigo",ref));}
    @Transactional public Object guardarEstrategia(Authentication a,long id,Long ref,Estrategia e){
        editable(id,actor(a));exigir(e.tipo()!=null&&CRUCES.contains(e.tipo()),"Seleccione FO, DO, FA o DA");String c=texto(e.codigo(),50),n=texto(e.nombre(),255),desc=texto(e.descripcion(),2000);
        exigir(e.factores()!=null&&e.factores().size()>=2&&e.factores().size()<=100,"Seleccione entre 2 y 100 factores");
        var ids=new LinkedHashSet<>(e.factores());var tipos=new HashSet<String>();
        for(Long f:ids){exigir(f!=null,"Factor inválido");var rows=db.queryForList("SELECT tipo FROM foda_factor WHERE id_diagnostico=? AND id=?",id,f);exigir(!rows.isEmpty(),"Factor no disponible en este diagnóstico");tipos.add((String)rows.get(0).get("tipo"));}
        exigir(tipos.equals(Set.of(e.tipo().substring(0,1),e.tipo().substring(1))),"Los factores deben corresponder exactamente al cuadrante "+e.tipo());
        if(ref==null)ref=db.queryForObject("INSERT INTO foda_estrategia(id_diagnostico,tipo,codigo,nombre,descripcion) VALUES (?,?,?,?,?) RETURNING id",Long.class,id,e.tipo(),c,n,desc);
        else {estrategia(id,ref);db.update("UPDATE foda_estrategia SET tipo=?,codigo=?,nombre=?,descripcion=? WHERE id=? AND id_diagnostico=?",e.tipo(),c,n,desc,ref,id);db.update("DELETE FROM foda_estrategia_factor WHERE id_estrategia=?",ref);}
        for(Long f:ids)db.update("INSERT INTO foda_estrategia_factor(id_diagnostico,id_estrategia,id_factor) VALUES (?,?,?)",id,ref,f);tocar(id);return Map.of("id",ref);
    }
    @Transactional public void quitarEstrategia(Authentication a,long id,long ref){editable(id,actor(a));estrategia(id,ref);exigir(db.queryForObject("SELECT count(*) FROM foda_estrategia_oei WHERE id_estrategia=?",Long.class,ref)==0,"Retire las alineaciones antes de eliminar la estrategia");db.update("DELETE FROM foda_estrategia WHERE id=?",ref);tocar(id);}
    public Object oei(Authentication a,long id,String q,int page,int size){var u=actor(a);diagnostico(id,u,false);return pagina("(SELECT id_objetivo AS id,codigo,nombre,inicio,fin FROM objetivo_estrategico WHERE id_entidad=? AND estado='VALIDADO') t"," WHERE (lower(codigo) LIKE ? OR lower(nombre) LIKE ?)"," ORDER BY codigo,id",page,size,u.entidad(),patron(q),patron(q));}
    @Transactional public void alinear(Authentication a,long id,long ref,long objetivo,boolean quitar){var u=actor(a);editable(id,u);estrategia(id,ref);
        if(quitar)db.update("DELETE FROM foda_estrategia_oei WHERE id_estrategia=? AND id_objetivo=?",ref,objetivo);
        else {exigir(db.queryForObject("SELECT count(*) FROM objetivo_estrategico WHERE id_objetivo=? AND id_entidad=? AND estado='VALIDADO'",Long.class,objetivo,u.entidad())==1,"Seleccione un OEI validado de su institución");db.update("INSERT INTO foda_estrategia_oei(id_estrategia,id_objetivo) VALUES (?,?) ON CONFLICT DO NOTHING",ref,objetivo);}tocar(id);
    }
    public Object sinUsar(Authentication a,long id,int page,int size){diagnostico(id,actor(a),false);return pagina("foda_factor t"," WHERE id_diagnostico=? AND NOT EXISTS (SELECT 1 FROM foda_estrategia_factor l WHERE l.id_factor=t.id)"," ORDER BY tipo,codigo,id",page,size,id);}
    @Transactional public void finalizar(Authentication a,long id){var u=actor(a);editable(id,u);exigir(Boolean.TRUE.equals(matriz(id,true).get("valida"))&&Boolean.TRUE.equals(matriz(id,false).get("valida")),"Complete las ponderaciones de ambas matrices");
        exigir(db.queryForObject("SELECT count(*) FROM foda_estrategia WHERE id_diagnostico=?",Long.class,id)>0,"Registre al menos una estrategia");
        exigir(db.queryForObject("SELECT count(*) FROM foda_estrategia s WHERE id_diagnostico=? AND NOT EXISTS (SELECT 1 FROM foda_estrategia_oei l JOIN objetivo_estrategico o ON o.id_objetivo=l.id_objetivo WHERE l.id_estrategia=s.id AND o.estado='VALIDADO' AND o.id_entidad=?)",Long.class,id,u.entidad())==0,"Vincule cada estrategia con al menos un OEI validado");
        db.update("UPDATE foda_diagnostico SET estado='FINALIZADO',fecha_actualizacion=now() WHERE id=?",id);
    }
}

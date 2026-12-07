package snp.sipeip.sipeip2.service.Clasificacion;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class ClasificacionService {
    private final JdbcTemplate jdbc;
    public ClasificacionService(JdbcTemplate jdbc){this.jdbc=jdbc;}
    public record Registro(Long id,String codigo,String nombre,String descripcion,String estado,Long padreId,String padreNombre){}
    public record Solicitud(String codigo,String nombre,String descripcion,String estado,Long padreId){}
    public record Pagina(List<Registro> content,long totalElements,int totalPages,int number,int size){}
    private enum Tipo {
        macrosector(null), sector("macrosector"), subsector("sector");
        final String padre;
        Tipo(String padre){this.padre=padre;}
        String id(){return "id_"+name();}
    }
    private Tipo tipo(String valor){try{return Tipo.valueOf(valor);}catch(IllegalArgumentException e){throw error(HttpStatus.NOT_FOUND,"Catálogo no encontrado");}}
    private ResponseStatusException error(HttpStatus estado,String mensaje){return new ResponseStatusException(estado,mensaje);}
    private String requerido(String v,int max){if(v==null||v.isBlank()||v.trim().length()>max)throw error(HttpStatus.BAD_REQUEST,"Campo obligatorio o longitud inválida");return v.trim();}
    private String estado(String v){if(!Set.of("ACTIVO","INACTIVO").contains(v==null?"":v))throw error(HttpStatus.BAD_REQUEST,"Estado inválido");return v;}
    // Todos los cambios de clasificación y entidad comparten este bloqueo transaccional.
    public void bloquear(){jdbc.execute("SELECT pg_advisory_xact_lock(782451003)");}
    private String select(Tipo t){return "SELECT c."+t.id()+" AS id,c.codigo,c.nombre,c.descripcion,c.estado,"+(t.padre==null?"NULL::bigint AS padre_id,NULL::text AS padre_nombre":"c.id_"+t.padre+" AS padre_id,p.nombre AS padre_nombre")+" FROM "+t.name()+" c "+(t.padre==null?"":"JOIN "+t.padre+" p ON p.id_"+t.padre+"=c.id_"+t.padre);}
    private List<Registro> consultar(Tipo t,String sufijo,Object... args){return jdbc.query(select(t)+sufijo,(rs,i)->new Registro(rs.getLong("id"),rs.getString("codigo"),rs.getString("nombre"),rs.getString("descripcion"),rs.getString("estado"),rs.getObject("padre_id",Long.class),rs.getString("padre_nombre")),args);}
    public Registro obtener(String tipo,Long id){Tipo t=tipo(tipo);return consultar(t," WHERE c."+t.id()+"=?",id).stream().findFirst().orElseThrow(()->error(HttpStatus.NOT_FOUND,"Registro no encontrado"));}
    public Pagina listar(String tipo,String buscar,String estado,Long padreId,int page,int size){
        Tipo t=tipo(tipo);if(page<0||size<1||size>50)throw error(HttpStatus.BAD_REQUEST,"Paginación inválida");
        String where=" WHERE (lower(c.codigo) LIKE ? OR lower(c.nombre) LIKE ?)";
        String q="%"+buscar.trim().toLowerCase(Locale.ROOT)+"%";List<Object> args=new ArrayList<>(List.of(q,q));
        if(!estado.isBlank()){where+=" AND c.estado=?";args.add(estado(estado));}
        if(padreId!=null){if(t.padre==null)throw error(HttpStatus.BAD_REQUEST,"No existe nivel superior");where+=" AND c.id_"+t.padre+"=?";args.add(padreId);}
        long count=jdbc.queryForObject("SELECT count(*) FROM "+t.name()+" c"+where,Long.class,args.toArray());
        args.add(size);args.add((long)page*size);
        return new Pagina(consultar(t,where+" ORDER BY c.nombre,c."+t.id()+" LIMIT ? OFFSET ?",args.toArray()),count,(int)Math.ceil(count/(double)size),page,size);
    }
    public List<Registro> opciones(String tipo,Long padreId,boolean soloActivos){Tipo t=tipo(tipo);String where=" WHERE 1=1";List<Object> args=new ArrayList<>();if(soloActivos)where+=" AND c.estado='ACTIVO'";if(padreId!=null){if(t.padre==null)throw error(HttpStatus.BAD_REQUEST,"No existe nivel superior");where+=" AND c.id_"+t.padre+"=?";args.add(padreId);}return consultar(t,where+" ORDER BY c.nombre,c."+t.id(),args.toArray());}
    private boolean dependencias(Tipo t,Long id){String sql=switch(t){case macrosector->"SELECT count(*) FROM sector WHERE id_macrosector=? AND estado='ACTIVO'";case sector->"SELECT count(*) FROM subsector WHERE id_sector=? AND estado='ACTIVO'";case subsector->"SELECT count(*) FROM entidad WHERE id_subsector=? AND upper(estado)='ACTIVO'";};return jdbc.queryForObject(sql,Long.class,id)>0;}
    public Registro subsectorActivo(Long id){if(id==null)throw error(HttpStatus.BAD_REQUEST,"Seleccione un subsector");Registro sub=obtener("subsector",id);Registro sec=obtener("sector",sub.padreId());Registro mac=obtener("macrosector",sec.padreId());if(!"ACTIVO".equals(sub.estado())||!"ACTIVO".equals(sec.estado())||!"ACTIVO".equals(mac.estado()))throw error(HttpStatus.CONFLICT,"La clasificación debe estar activa");return sub;}
    @Transactional
    public Registro guardar(String tipo,Long id,Solicitud d){
        bloquear();Tipo t=tipo(tipo);Registro previo=id==null?null:obtener(tipo,id);
        String codigo=requerido(d.codigo(),50),nombre=requerido(d.nombre(),255),estado=estado(d.estado());
        if(t.padre!=null){if(d.padreId()==null)throw error(HttpStatus.BAD_REQUEST,"Seleccione el nivel superior");Registro padre=obtener(t.padre,d.padreId());if("ACTIVO".equals(estado)&&!"ACTIVO".equals(padre.estado()))throw error(HttpStatus.CONFLICT,"El nivel superior está inactivo");}
        else if(d.padreId()!=null)throw error(HttpStatus.BAD_REQUEST,"El macrosector no tiene padre");
        if(id!=null&&"INACTIVO".equals(estado)&&dependencias(t,id))throw error(HttpStatus.CONFLICT,"Existen dependencias activas");
        if(d.descripcion()!=null&&d.descripcion().length()>4000)throw error(HttpStatus.BAD_REQUEST,"Descripción demasiado larga");
        String sql="SELECT count(*) FROM "+tipo+" WHERE lower(btrim(codigo))=lower(btrim(?))";
        Long duplicados=id==null?jdbc.queryForObject(sql,Long.class,codigo):jdbc.queryForObject(sql+" AND "+t.id()+"<>?",Long.class,codigo,id);
        if(duplicados>0)throw error(HttpStatus.CONFLICT,"Código duplicado");
        List<Object> args=new ArrayList<>(Arrays.asList(codigo,nombre,d.descripcion(),estado));
        if(t.padre!=null)args.add(d.padreId());
        if(id==null){id=jdbc.queryForObject("INSERT INTO "+tipo+" (codigo,nombre,descripcion,estado"+(t.padre==null?"":",id_"+t.padre)+") VALUES (?,?,?,?"+(t.padre==null?"":",?")+") RETURNING "+t.id(),Long.class,args.toArray());}
        else {args.add(id);jdbc.update("UPDATE "+tipo+" SET codigo=?,nombre=?,descripcion=?,estado=?,fecha_actualizacion=CURRENT_TIMESTAMP"+(t.padre==null?"":",id_"+t.padre+"=?")+" WHERE "+t.id()+"=?",args.toArray());}
        if(t==Tipo.subsector&&previo!=null&&!nombre.equals(previo.nombre()))jdbc.update("UPDATE entidad SET subsector=?,fecha_actualizacion=CURRENT_TIMESTAMP WHERE id_subsector=?",nombre,id);
        return obtener(tipo,id);
    }
    @Transactional public Registro cambiarEstado(String tipo,Long id,String estado){bloquear();Registro r=obtener(tipo,id);return guardar(tipo,id,new Solicitud(r.codigo(),r.nombre(),r.descripcion(),estado,r.padreId()));}
}

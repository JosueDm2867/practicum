package snp.sipeip.sipeip2.service.Reporte;

import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReportesService {
    private final JdbcTemplate db;
    public ReportesService(JdbcTemplate db) { this.db=db; }
    record Informe(String titulo,String permiso,String sql,String orden) {}
    private static final Map<String,Informe> INFORMES = new LinkedHashMap<>();
    static {
        agregar("institucional","Unidades institucionales","UNIDAD_CONSULTAR","SELECT x.id_unidad_organizacional id,x.nombre,x.estado FROM unidad_organizacional x JOIN entidad e ON e.id_entidad=x.id_entidad WHERE e.id=?","id");
        agregar("oei","Objetivos estratégicos","OEI_CONSULTAR","SELECT o.id_objetivo id,o.codigo,o.nombre,o.estado,o.inicio,o.fin FROM objetivo_estrategico o JOIN entidad e ON e.id_entidad=o.id_entidad WHERE e.id=?","id");
        agregar("foda","Diagnóstico FODA","FODA_CONSULTAR","SELECT d.id,d.codigo,d.nombre,d.estado, sum(f.peso*f.calificacion) FILTER(WHERE f.tipo IN ('F','D')) mefi,sum(f.peso*f.calificacion) FILTER(WHERE f.tipo IN ('O','A')) mefe FROM foda_diagnostico d JOIN entidad e ON e.id_entidad=d.id_entidad LEFT JOIN foda_factor f ON f.id_diagnostico=d.id WHERE e.id=? GROUP BY d.id","id");
        agregar("planes","Planes institucionales","PLAN_CONSULTAR","SELECT id_plan_institucional id,codigo,nombre_plan,estado_flujo,fecha_inicio,fecha_fin FROM plan_institucional WHERE id_entidad=?","id");
        agregar("programas","Programas institucionales","PROGRAMA_CONSULTAR","SELECT id_programa id,codigo,nombre_programa,estado_flujo,fecha_inicio,fecha_fin FROM programa WHERE id_entidad=?","id");
        agregar("proyectos","Proyectos de inversión","PROYECTO_CONSULTAR","SELECT id_proyecto id,codigo,nombre,estado_flujo,fecha_inicio,fecha_fin FROM proyecto_inversion WHERE id_entidad=?","id");
        agregar("cronograma","Cronograma valorado","PROYECTO_CONSULTAR","SELECT c.id,p.nombre proyecto,m.resumen actividad,c.anio,c.mes,c.monto FROM proyecto_cronograma c JOIN proyecto_inversion p ON p.id_proyecto=c.id_proyecto JOIN proyecto_marco m ON m.id=c.id_marco AND m.id_proyecto=c.id_proyecto WHERE p.id_entidad=?","id");
        agregar("dictamenes","Dictámenes de inversión","PROYECTO_DICTAMEN_CONSULTAR","SELECT d.id,p.nombre proyecto,d.tipo,d.estado,d.numero,d.fecha_emision,d.vigente_hasta FROM proyecto_dictamen d JOIN proyecto_inversion p ON p.id_proyecto=d.id_proyecto WHERE p.id_entidad=?","id");
        agregar("presupuesto","Presupuesto y financiamiento","PRESUPUESTO_CONSULTAR","SELECT d.id,p.nombre proyecto,b.estado,c.anio,d.fuente,d.grupo,d.monto FROM presupuesto_detalle d JOIN presupuesto_formulacion b ON b.id=d.id_presupuesto JOIN proyecto_inversion p ON p.id_proyecto=b.id_proyecto JOIN proyecto_cronograma c ON c.id=d.id_cronograma AND c.id_proyecto=p.id_proyecto WHERE p.id_entidad=?","id");
        agregar("ejecucion","Ejecución financiera anual","PRESUPUESTO_CONSULTAR","SELECT p.id_proyecto,p.nombre,f.anio,f.inicial,f.codificado,f.comprometido,f.devengado,f.pagado FROM seguimiento_financiero_anual f JOIN proyecto_inversion p ON p.id_proyecto=f.id_proyecto WHERE p.id_entidad=?","id_proyecto,anio");
        agregar("seguimiento","Cumplimiento validado","SEGUIMIENTO_CONSULTAR","SELECT id,tipo,instrumento,nombre,anio,objetivo,resultado,cumplimiento FROM seguimiento_cumplimiento WHERE entidad=? AND estado='VALIDADO'","id");
        agregar("correctivas","Acciones correctivas","SEGUIMIENTO_CONSULTAR","SELECT c.id,s.nombre indicador,s.anio,c.descripcion,c.responsable,c.plazo,c.estado FROM seguimiento_accion_correctiva c JOIN seguimiento_meta s ON s.id=c.id_seguimiento WHERE s.entidad=?","id");
    }
    private static void agregar(String k,String t,String p,String sql,String o){INFORMES.put(k,new Informe(t,p,sql,o));}
    public static boolean tiene(Authentication a,String p){return a!=null&&a.isAuthenticated()&&a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals(p));}
    public static void exigir(Authentication a,String p){if(!tiene(a,p))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Sin permiso");}
    public static boolean admin(Authentication a){return tiene(a,"ROLE_ADMIN");}
    private long entidad(Authentication a){
        var l=db.queryForList("SELECT e.id FROM usuarios u JOIN roles r ON r.id_rol=u.id_rol JOIN unidad_organizacional x ON x.id_unidad_organizacional=u.id_unidad_organizacional JOIN entidad e ON e.id_entidad=x.id_entidad WHERE u.correo=? AND u.estado='ACTIVO' AND r.estado='ACTIVO' AND x.estado='ACTIVO' AND e.estado='ACTIVO'",a.getName());
        if(l.size()!=1)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Sin institución activa");
        return ((Number)l.get(0).get("id")).longValue();
    }
    public Object catalogo(Authentication a){exigir(a,"REPORTE_CONSULTAR");return INFORMES.entrySet().stream().filter(e->tiene(a,e.getValue().permiso())).map(e->Map.of("codigo",e.getKey(),"titulo",e.getValue().titulo())).toList();}
    record Consulta(String titulo,String sql,String orden,Object[] args) {}
    private Consulta consulta(Authentication a,String tipo,boolean exportar){
        if(tipo.equals("auditoria")){
            exigir(a,"AUDITORIA_CONSULTAR");if(exportar)exigir(a,"AUDITORIA_EXPORTAR");
            String sql="SELECT id,fecha,usuario,rol,modulo,metodo,ruta,estado_http,resultado"+(admin(a)?",ip":"")+" FROM auditoria_evento";
            return admin(a)?new Consulta("Auditoría digital",sql,"id DESC",new Object[]{}):new Consulta("Auditoría institucional",sql+" WHERE entidad=?","id DESC",new Object[]{entidad(a)});
        }
        exigir(a,"REPORTE_CONSULTAR");exigir(a,"REPORTE_GENERAR");if(exportar)exigir(a,"REPORTE_EXPORTAR");
        Informe i=INFORMES.get(tipo);if(i==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Reporte inexistente");
        exigir(a,i.permiso());if(tipo.equals("dictamenes"))exigir(a,"PROYECTO_CONSULTAR");
        return new Consulta(i.titulo(),i.sql(),i.orden(),new Object[]{entidad(a)});
    }
    public Object pagina(Authentication a,String tipo,int page,int size){
        Consulta c=consulta(a,tipo,false);size=Math.max(1,Math.min(50,size));page=Math.max(0,page);
        long total=db.queryForObject("SELECT count(*) FROM ("+c.sql()+") t",Long.class,c.args());
        var args=new ArrayList<Object>(Arrays.asList(c.args()));args.add(size);args.add((long)page*size);
        return Map.of("content",db.queryForList(c.sql()+" ORDER BY "+c.orden()+" LIMIT ? OFFSET ?",args.toArray()),"totalElements",total,"totalPages",(total+size-1)/size);
    }
    public byte[] exportar(Authentication a,String tipo,String formato){
        Consulta c=consulta(a,tipo,true);var rows=db.queryForList(c.sql()+" ORDER BY "+c.orden()+" LIMIT 5001",c.args());
        if(rows.size()>5000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Exportación limitada a 5000 registros");
        return switch(formato){case "pdf"->pdf(c.titulo(),rows);case "csv"->csv(rows);default->throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Formato inválido");};
    }
    public static byte[] pdf(String titulo,java.util.List<Map<String,Object>> rows){
        try {var out=new ByteArrayOutputStream();var doc=new Document(PageSize.A4.rotate(),24,24,24,24);PdfWriter.getInstance(doc,out);doc.open();
            doc.add(new Paragraph("SIPeIP 2.0 | "+titulo,new Font(Font.HELVETICA,16,Font.BOLD)));doc.add(new Paragraph("Generado: "+java.time.OffsetDateTime.now()+" | Registros: "+rows.size()));doc.add(new Paragraph(" "));
            if(rows.isEmpty())doc.add(new Paragraph("Sin registros"));else{var keys=rows.get(0).keySet();var t=new PdfPTable(keys.size());t.setWidthPercentage(100);for(String k:keys)t.addCell(new Phrase(k,new Font(Font.HELVETICA,8,Font.BOLD)));t.setHeaderRows(1);for(var row:rows)for(String k:keys)t.addCell(new Phrase(Objects.toString(row.get(k),""),new Font(Font.HELVETICA,8)));doc.add(t);}doc.close();return out.toByteArray();
        }catch(Exception e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"No se pudo generar PDF",e);}
    }
    private static String celda(Object o){String s=Objects.toString(o,"");if(!(o instanceof Number)&&s.stripLeading().matches("(?s)^[=+@\\-].*"))s="'"+s;if(s.startsWith("\t")||s.startsWith("\r")||s.startsWith("\n"))s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
    private static byte[] csv(java.util.List<Map<String,Object>> rows){var b=new StringBuilder("\uFEFF");if(!rows.isEmpty()){var keys=rows.get(0).keySet();b.append(keys.stream().map(ReportesService::celda).collect(java.util.stream.Collectors.joining(";"))).append("\r\n");for(var row:rows)b.append(keys.stream().map(k->celda(row.get(k))).collect(java.util.stream.Collectors.joining(";"))).append("\r\n");}return b.toString().getBytes(StandardCharsets.UTF_8);}
}

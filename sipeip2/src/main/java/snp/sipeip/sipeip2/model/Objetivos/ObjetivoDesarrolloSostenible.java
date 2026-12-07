package snp.sipeip.sipeip2.model.Objetivos;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObjetivoDesarrolloSostenible {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idOds;

    private String codigo;
    private String nombre;
    private String descripcion;
    private int anio;
    @Builder.Default
    private String estado = "INACTIVO";

    public ObjetivoDesarrolloSostenible(Long idOds, String codigo, String nombre, String descripcion, int anio) {
        this(idOds,codigo,nombre,descripcion,anio,"INACTIVO");
    }
}

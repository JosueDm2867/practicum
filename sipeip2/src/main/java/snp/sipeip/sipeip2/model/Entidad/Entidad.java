package snp.sipeip.sipeip2.model.Entidad;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Entidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEntidad;

    private String codigo;
    private String nombre;
    private String subsector;
    @Column(name = "id_subsector")
    private Long idSubsector;
    private String nivelGobierno;
    private String estado;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public Entidad(Long idEntidad, String codigo, String nombre, String subsector, String nivelGobierno, String estado, LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion) {
        this(idEntidad,codigo,nombre,subsector,null,nivelGobierno,estado,fechaCreacion,fechaActualizacion);
    }

    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }
}

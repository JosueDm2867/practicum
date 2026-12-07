package snp.sipeip.sipeip2.model.UnidadOrganizacional;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

import snp.sipeip.sipeip2.model.Entidad.Entidad;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnidadOrganizacional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUnidadOrganizacional;

    @Column(length = 50)
    private String codigo;

    @Column(name = "id_unidad_padre")
    private Long idUnidadPadre;

    private String nombre;
    private String responsable;
    @Column(name="id_responsable")
    private Long idResponsable;
    private String telefonoInterno;
    private String correo;
    private String estado; 

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public UnidadOrganizacional(Long id, String nombre, String responsable, String telefonoInterno, String correo, String estado, LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion, Entidad entidad) {
        this(id, null, null, nombre, responsable, null, telefonoInterno, correo, estado, fechaCreacion, fechaActualizacion, entidad);
    }

    @ManyToOne
    @JoinColumn(name = "id_entidad", nullable = false)
    private Entidad entidad;
}

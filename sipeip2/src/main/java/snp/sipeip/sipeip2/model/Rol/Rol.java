package snp.sipeip.sipeip2.model.Rol;

import jakarta.persistence.*;
import lombok.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import snp.sipeip.sipeip2.model.Permiso.Permiso;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRol;

    @Column(unique = true, length = 60)
    private String codigo;

    private String nombre;

    private String descripcion;

    @Builder.Default
    private String estado = "ACTIVO";

    @JsonIgnore
    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "rol_permiso",
        joinColumns = @JoinColumn(name = "id_rol"),
        inverseJoinColumns = @JoinColumn(name = "id_permiso")
    )
    private Set<Permiso> permisos = new HashSet<>();

    @JsonIgnore
    public boolean isActivo() {
        return "ACTIVO".equalsIgnoreCase(estado);
    }
}
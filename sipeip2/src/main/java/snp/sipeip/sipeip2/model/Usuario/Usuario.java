package snp.sipeip.sipeip2.model.Usuario;

import jakarta.persistence.*;
import lombok.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import snp.sipeip.sipeip2.model.Rol.Rol;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String apellido;

    @Column(unique = true, nullable = false)
    private String cedula;

    @Column(unique = true, nullable = false)
    private String correo;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false, length = 255)
    private String password;

    @Builder.Default
    private String estado = "ACTIVO";

    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaActualizacion;

    // Relación con el rol del usuario
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    // Fechas automáticas
    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    // Roles y permisos dinámicos
    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {

        List<GrantedAuthority> autoridades = new ArrayList<>();

        // Validar el estado del usuario y del rol
        if (!isEnabled()) {
            return autoridades;
        }

        // Compatibilidad con los nombres de roles anteriores
        if (rol.getNombre() != null &&
                !rol.getNombre().isBlank()) {

            autoridades.add(
                new SimpleGrantedAuthority(
                    "ROLE_" +
                    rol.getNombre().toUpperCase(Locale.ROOT)
                )
            );
        }

        // Código interno del rol
        if (rol.getCodigo() != null &&
                !rol.getCodigo().isBlank()) {

            autoridades.add(
                new SimpleGrantedAuthority(
                    "ROLE_" + rol.getCodigo()
                )
            );
        }

        // Permisos dinámicos registrados en PostgreSQL
        if (rol.getPermisos() != null) {

            rol.getPermisos().stream()

                // Solamente permisos activos
                .filter(permiso -> permiso.isActivo())

                // Validar código del permiso
                .filter(permiso ->
                    permiso.getCodigo() != null &&
                    !permiso.getCodigo().isBlank()
                )

                // Convertir permiso en autoridad
                .map(permiso ->
                    new SimpleGrantedAuthority(
                        permiso.getCodigo()
                    )
                )

                // Agregar autoridad
                .forEach(autoridades::add);
        }

        // Evitar autoridades duplicadas
        return autoridades.stream()
                .distinct()
                .toList();
    }

    // Identificador para autenticación
    @Override
    @JsonIgnore
    public String getUsername() {
        return correo;
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // Validar que tanto el usuario como su rol estén activos
    @Override
    @JsonIgnore
    public boolean isEnabled() {

        return "ACTIVO".equalsIgnoreCase(estado)
                && rol != null
                && rol.isActivo();
    }
}
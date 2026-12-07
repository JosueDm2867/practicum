package snp.sipeip.sipeip2.model.Auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
public class AuthRequest {

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingrese un correo válido")
    @Size(max = 254)
    private String correo;

    @ToString.Exclude
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(max = 128)
    private String password;
}

package com.gorrashop.gorra_shop.dto;

import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterDto(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 100,
                message = "El nombre debe tener entre 3 y 100 caracteres")
        String name,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es valido")
        @Size(max = 150,
                message = "El correo es demasiado largo")
        String email,

        @NotBlank(message = "El telefono es obligatorio")
        @Pattern(regexp = "^[0-9]{10}$",
                message = "El telefono debe tener 10 digitos")
        String phone,

        @NotBlank(message = "La direccion es obligatoria")
        @Size(min = 5, max = 250,
                message = "La direccion debe tener entre 5 y 250 caracteres")
        String address,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 12, max = 72,
                message = "La contraseña debe tener entre 12 y 72 caracteres")
        String password,

        @NotBlank(message = "Confirma tu contraseña")
        String confirmPassword

) {

    @AssertTrue(message = "Las contraseñas no coinciden")
    public boolean isPasswordConfirmed() {

        return password != null
                && password.equals(confirmPassword);
    }

    @AssertTrue(message = "La contraseña no debe superar los 72 bytes")
    public boolean isPasswordLengthValid() {

        return password == null
                || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    @Override
    public String toString() {

        return "RegisterDto[datos protegidos]";
    }
}

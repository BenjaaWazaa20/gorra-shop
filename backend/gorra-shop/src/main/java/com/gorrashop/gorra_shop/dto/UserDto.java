
package com.gorrashop.gorra_shop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserDto(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100,
          message = "El nombre debe tener entre 3 y 100 caracteres")
    String name,

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo electronico no es valido")
    @Size(max = 150,
          message = "El correo no puede superar los 150 caracteres")
    String email,

    @NotBlank(message = "El telefono es obligatorio")
    @Pattern(
        regexp = "^[0-9]{10}$",
        message = "El telefono debe contener 10 digitos"
    )
    String phone,

    @NotBlank(message = "La direccion es obligatoria")
    @Size(min = 5, max = 250,
          message = "La direccion debe tener entre 5 y 250 caracteres")
    String address

) {
}

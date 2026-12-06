package com.gorrashop.gorra_shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryDto(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100,
          message = "El nombre debe tener entre 2 y 100 caracteres")
    String name,

    @Size(max = 500,
          message = "La descripcion no puede superar los 500 caracteres")
    String description,

    @NotNull(message = "El estado es obligatorio")
    Boolean active

) {
}
package com.gorrashop.gorra_shop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record OrderProductDto(

    @NotBlank(message = "El identificador de la gorra es obligatorio")
    @Pattern(
        regexp = "^[a-fA-F0-9]{24}$",
        message = "El identificador de la gorra no es valido"
    )
    String capId,

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1,
         message = "La cantidad debe ser mayor o igual a 1")
    Integer quantity

) {
}
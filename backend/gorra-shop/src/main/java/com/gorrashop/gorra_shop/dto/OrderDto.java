package com.gorrashop.gorra_shop.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record OrderDto(

    @NotBlank(message = "El identificador del cliente es obligatorio")
    @Pattern(
        regexp = "^[a-fA-F0-9]{24}$",
        message = "El identificador del cliente no es valido"
    )
    String userId,

    @NotEmpty(message = "El pedido debe contener al menos un producto")
    List<@NotNull @Valid OrderProductDto> products

) {
}
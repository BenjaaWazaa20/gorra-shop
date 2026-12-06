
package com.gorrashop.gorra_shop.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CapDto(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100,
          message = "El nombre debe tener entre 2 y 100 caracteres")
    String name,

    @NotBlank(message = "La descripcion es obligatoria")
    @Size(max = 500,
          message = "La descripcion no puede superar los 500 caracteres")
    String description,

    @NotBlank(message = "La marca es obligatoria")
    @Size(max = 100,
          message = "La marca no puede superar los 100 caracteres")
    String brand,

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01",
                message = "El precio debe ser mayor que cero")
    @Digits(integer = 8, fraction = 2,
            message = "El precio debe tener un maximo de 2 decimales y 8 enteros")
    BigDecimal price,

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0,
         message = "El stock no puede ser negativo")
    Integer stock,

    @NotBlank(message = "La categoria es obligatoria")
    @Pattern(
        regexp = "^[a-fA-F0-9]{24}$",
        message = "El identificador de la categoria no es valido"
    )
    String categoryId,

    @Size(max = 500,
          message = "La ruta de la imagen es demasiado larga")
    String image,

    @NotNull(message = "El estado es obligatorio")
    Boolean active

) {
}

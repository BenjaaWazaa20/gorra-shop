
package com.gorrashop.gorra_shop.controller;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.gorrashop.gorra_shop.model.Cap;
import com.gorrashop.gorra_shop.model.Category;
import com.gorrashop.gorra_shop.service.CapService;
import com.gorrashop.gorra_shop.service.CategoryService;

@Controller
@RequestMapping("/catalog")
public class CatalogController {

    private final CapService capService;
    private final CategoryService categoryService;

    public CatalogController(
            CapService capService,
            CategoryService categoryService) {

        this.capService = capService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String catalog(
            @RequestParam(name = "search", required = false)
            String search,

            @RequestParam(name = "categoryId", required = false)
            String categoryId,

            @RequestParam(name = "minPrice", required = false)
            BigDecimal minPrice,

            @RequestParam(name = "maxPrice", required = false)
            BigDecimal maxPrice,

            @RequestParam(name = "sort", defaultValue = "default")
            String sort,

            Model model) {

        // BUSQUEDA POR NOMBRE

        List<Cap> caps;

        if (search != null && !search.isBlank()) {

            caps = capService.searchByName(search.trim());

        } else {

            caps = capService.findActive();
        }

        // FILTRO POR CATEGORIA

        if (categoryId != null && !categoryId.isBlank()) {

            caps = caps.stream()
                    .filter(cap -> cap.getCategoryId()
                            .toHexString()
                            .equalsIgnoreCase(categoryId))
                    .toList();
        }

        // VALIDACION DE PRECIOS

        String filterError = null;

        if ((minPrice != null && minPrice.signum() < 0)
                || (maxPrice != null && maxPrice.signum() < 0)) {

            filterError = "Los precios no pueden ser negativos.";

        } else if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            filterError = "El precio minimo no puede superar al maximo.";
        }

        // FILTROS POR PRECIO

        if (filterError == null) {

            if (minPrice != null) {

                caps = caps.stream()
                        .filter(cap -> cap.getPrice()
                                .compareTo(minPrice) >= 0)
                        .toList();
            }

            if (maxPrice != null) {

                caps = caps.stream()
                        .filter(cap -> cap.getPrice()
                                .compareTo(maxPrice) <= 0)
                        .toList();
            }
        }

        // ORDENAMIENTO

        switch (sort) {

            case "price-asc" -> caps = caps.stream()
                    .sorted(Comparator.comparing(Cap::getPrice))
                    .toList();

            case "price-desc" -> caps = caps.stream()
                    .sorted(Comparator.comparing(Cap::getPrice)
                            .reversed())
                    .toList();

            default -> {
                sort = "default";
            }
        }

        // CATEGORIAS DISPONIBLES

        List<Category> categories =
                categoryService.findActive();

        // DATOS PARA THYMELEAF

        model.addAttribute("caps", caps);
        model.addAttribute("categories", categories);
        model.addAttribute("totalProducts", caps.size());

        model.addAttribute(
                "search",
                search == null ? "" : search.trim()
        );

        model.addAttribute(
                "categoryId",
                categoryId == null ? "" : categoryId
        );

        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("sort", sort);
        model.addAttribute("filterError", filterError);

        return "catalog";
    }

    @GetMapping("/{id}")
public String productDetail(
        @PathVariable("id") String id,
        Model model) {

    // VALIDAR IDENTIFICADOR

    if (!ObjectId.isValid(id)) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Producto no encontrado"
        );
    }

    try {

        // CONSULTAR PRODUCTO

        Cap cap = capService.findById(id);

        // VALIDAR PRODUCTO ACTIVO

        if (!Boolean.TRUE.equals(cap.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Producto no disponible"
            );
        }

        // CONSULTAR CATEGORIA

        Category category = categoryService.findById(
                cap.getCategoryId().toHexString()
        );

        // VALIDAR CATEGORIA ACTIVA

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Producto no disponible"
            );
        }

        // ENVIAR DATOS A THYMELEAF

        model.addAttribute("cap", cap);
        model.addAttribute("category", category);

        return "product-detail";

    } catch (ResourceNotFoundException ex) {

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Producto no encontrado"
        );
    }
}

}

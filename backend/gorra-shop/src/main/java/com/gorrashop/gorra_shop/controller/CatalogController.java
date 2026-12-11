
package com.gorrashop.gorra_shop.controller;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.bson.types.ObjectId;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;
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

        List<Category> categories =
                categoryService.findActive();

        boolean hasSearch =
                search != null && !search.isBlank();

        boolean hasCategory =
                categoryId != null && !categoryId.isBlank();

        boolean hasPrice =
                minPrice != null || maxPrice != null;

        String filterError = null;

        // VALIDAR PRECIOS

        if ((minPrice != null && minPrice.signum() < 0)
                || (maxPrice != null && maxPrice.signum() < 0)) {

            filterError =
                    "Los precios no pueden ser negativos.";

        } else if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            filterError =
                    "El precio minimo no puede superar al maximo.";
        }

        // VALIDAR CATEGORIA

        if (hasCategory && categories.stream()
                .noneMatch(category ->
                    category.getId().toHexString()
                        .equalsIgnoreCase(categoryId))) {

            filterError = "La categoria no esta disponible.";
        }

        List<Cap> caps;

        if (filterError != null) {

            caps = List.of();

        } else {

            // LIMITES PREDETERMINADOS

            BigDecimal minimum = minPrice == null
                    ? BigDecimal.ZERO
                    : minPrice;

            BigDecimal maximum = maxPrice == null
                    ? new BigDecimal("99999999.99")
                    : maxPrice;

            // CONSULTAS PERSONALIZADAS DE MONGODB

            if (hasCategory && hasPrice) {

                caps = capService.findByCategoryAndPriceRange(
                        categoryId, minimum, maximum);

            } else if (hasPrice) {

                caps = capService.findByPriceRange(
                        minimum, maximum);

            } else if (hasCategory) {

                caps = capService.findByCategory(categoryId);

            } else if (hasSearch) {

                caps = capService.searchByNameOrBrand(search);

            } else {

                caps = capService.findActive();
            }

            // COMBINAR BUSQUEDA CON OTROS FILTROS

            if (hasSearch && (hasCategory || hasPrice)) {

                Set<ObjectId> matchingIds =
                        capService.searchByNameOrBrand(search)
                            .stream()
                            .map(Cap::getId)
                            .collect(Collectors.toSet());

                caps = caps.stream()
                        .filter(cap ->
                            matchingIds.contains(cap.getId()))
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

            default -> sort = "default";
        }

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

        if (!ObjectId.isValid(id)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Producto no encontrado"
            );
        }

        try {

            Cap cap = capService.findById(id);

            if (!Boolean.TRUE.equals(cap.getActive())) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no disponible"
                );
            }

            Category category = categoryService.findById(
                    cap.getCategoryId().toHexString()
            );

            if (!Boolean.TRUE.equals(category.getActive())) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no disponible"
                );
            }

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

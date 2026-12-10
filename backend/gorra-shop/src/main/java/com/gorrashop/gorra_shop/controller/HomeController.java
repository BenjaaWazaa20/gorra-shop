
package com.gorrashop.gorra_shop.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.gorrashop.gorra_shop.model.Cap;
import com.gorrashop.gorra_shop.model.Category;
import com.gorrashop.gorra_shop.service.CapService;
import com.gorrashop.gorra_shop.service.CategoryService;

@Controller
public class HomeController {

    private final CapService capService;
    private final CategoryService categoryService;

    public HomeController(
            CapService capService,
            CategoryService categoryService) {

        this.capService = capService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String home(Model model) {

        // Obtener productos destacados
        List<Cap> featuredCaps = capService.findActive()
                .stream()
                .filter(cap -> cap.getStock() > 0)
                .sorted((a, b) -> a.getId().compareTo(b.getId()))
                .limit(8)
                .toList();

        // Obtener categorias destacadas
        List<Category> featuredCategories =
                categoryService.findActive()
                        .stream()
                        .sorted((a, b) ->
                                a.getName().compareToIgnoreCase(b.getName()))
                        .limit(6)
                        .toList();

        // Enviar informacion a Thymeleaf
        model.addAttribute("featuredCaps", featuredCaps);

        model.addAttribute(
                "featuredCategories",
                featuredCategories
        );

        return "index";
    }
}

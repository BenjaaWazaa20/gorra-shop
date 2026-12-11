
package com.gorrashop.gorra_shop.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gorrashop.gorra_shop.dto.CapDto;
import com.gorrashop.gorra_shop.dto.CategoryDto;
import com.gorrashop.gorra_shop.model.Cap;
import com.gorrashop.gorra_shop.model.Category;
import com.gorrashop.gorra_shop.service.CapService;
import com.gorrashop.gorra_shop.service.CategoryService;
import com.gorrashop.gorra_shop.exception.BadRequestException;
import com.gorrashop.gorra_shop.exception.ConflictException;
import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CapService capService;
    private final CategoryService categoryService;

    public AdminController(
            CapService capService,
            CategoryService categoryService) {

        this.capService = capService;
        this.categoryService = categoryService;
    }

    // PANEL PRINCIPAL

    @GetMapping
    public String dashboard(Model model) {

        model.addAttribute(
                "totalCaps", capService.findAll().size());

        model.addAttribute(
                "totalCategories", categoryService.findAll().size());

        model.addAttribute(
                "lowStock", capService.findLowStock(5).size());

        return "admin/index";
    }

    // CRUD DE GORRAS

    @GetMapping("/caps")
    public String listCaps(Model model) {

        model.addAttribute("capDto",
                new CapDto("", "", "", BigDecimal.ZERO,
                        0, "", "", true));

        model.addAttribute("editId", "");

        return loadCaps(model);
    }

    @GetMapping("/caps/edit/{id}")
    public String editCap(
            @PathVariable("id") String id,
            Model model,
            RedirectAttributes redirect) {

        try {

            Cap cap = capService.findById(id);

            model.addAttribute("capDto", new CapDto(
                    cap.getName(),
                    cap.getDescription(),
                    cap.getBrand(),
                    cap.getPrice(),
                    cap.getStock(),
                    cap.getCategoryId().toHexString(),
                    cap.getImage(),
                    cap.getActive()
            ));

            model.addAttribute("editId", id);

            return loadCaps(model);

        } catch (BadRequestException |
                 ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                    "errorMessage", ex.getMessage());

            return "redirect:/admin/caps";
        }
    }

    @PostMapping("/caps/save")
    public String saveCap(
            @Valid @ModelAttribute("capDto") CapDto dto,
            BindingResult result,
            @RequestParam(name = "id", defaultValue = "") String id,
            Model model,
            RedirectAttributes redirect) {

        model.addAttribute("editId", id);

        if (result.hasErrors()) {
            return loadCaps(model);
        }

        try {

            if (id.isBlank()) {

                capService.create(dto);

                redirect.addFlashAttribute(
                        "successMessage",
                        "Gorra registrada correctamente.");

            } else {

                capService.update(id, dto);

                redirect.addFlashAttribute(
                        "successMessage",
                        "Gorra actualizada correctamente.");
            }

            return "redirect:/admin/caps";

        } catch (BadRequestException |
                 ConflictException |
                 ResourceNotFoundException ex) {

            model.addAttribute(
                    "errorMessage", ex.getMessage());

            return loadCaps(model);
        }
    }

    @PostMapping("/caps/delete/{id}")
    public String deleteCap(
            @PathVariable("id") String id,
            RedirectAttributes redirect) {

        try {

            capService.delete(id);

            redirect.addFlashAttribute(
                    "successMessage",
                    "Gorra eliminada correctamente.");

        } catch (BadRequestException |
                 ConflictException |
                 ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                    "errorMessage", ex.getMessage());
        }

        return "redirect:/admin/caps";
    }

    private String loadCaps(Model model) {

        model.addAttribute("caps", capService.findAll());

        model.addAttribute(
                "categories", categoryService.findAll());

        return "admin/caps";
    }

    // CRUD DE CATEGORIAS

    @GetMapping("/categories")
    public String listCategories(Model model) {

        model.addAttribute("categoryDto",
                new CategoryDto("", "", true));

        model.addAttribute("editId", "");

        return loadCategories(model);
    }

    @GetMapping("/categories/edit/{id}")
    public String editCategory(
            @PathVariable("id") String id,
            Model model,
            RedirectAttributes redirect) {

        try {

            Category category = categoryService.findById(id);

            model.addAttribute("categoryDto", new CategoryDto(
                    category.getName(),
                    category.getDescription(),
                    category.getActive()
            ));

            model.addAttribute("editId", id);

            return loadCategories(model);

        } catch (BadRequestException |
                 ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                    "errorMessage", ex.getMessage());

            return "redirect:/admin/categories";
        }
    }

    @PostMapping("/categories/save")
    public String saveCategory(
            @Valid @ModelAttribute("categoryDto") CategoryDto dto,
            BindingResult result,
            @RequestParam(name = "id", defaultValue = "") String id,
            Model model,
            RedirectAttributes redirect) {

        model.addAttribute("editId", id);

        if (result.hasErrors()) {
            return loadCategories(model);
        }

        try {

            if (id.isBlank()) {

                categoryService.create(dto);

                redirect.addFlashAttribute(
                        "successMessage",
                        "Categoria registrada correctamente.");

            } else {

                categoryService.update(id, dto);

                redirect.addFlashAttribute(
                        "successMessage",
                        "Categoria actualizada correctamente.");
            }

            return "redirect:/admin/categories";

        } catch (BadRequestException |
                 ConflictException |
                 ResourceNotFoundException ex) {

            model.addAttribute(
                    "errorMessage", ex.getMessage());

            return loadCategories(model);
        }
    }

    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(
            @PathVariable("id") String id,
            RedirectAttributes redirect) {

        try {

            categoryService.delete(id);

            redirect.addFlashAttribute(
                    "successMessage",
                    "Categoria eliminada correctamente.");

        } catch (BadRequestException |
                 ConflictException |
                 ResourceNotFoundException ex) {

            redirect.addFlashAttribute(
                    "errorMessage", ex.getMessage());
        }

        return "redirect:/admin/categories";
    }

    private String loadCategories(Model model) {

        model.addAttribute(
                "categories", categoryService.findAll());

        return "admin/categories";
    }
}

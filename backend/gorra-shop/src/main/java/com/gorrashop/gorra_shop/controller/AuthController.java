
package com.gorrashop.gorra_shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gorrashop.gorra_shop.dto.RegisterDto;
import com.gorrashop.gorra_shop.exception.ConflictException;
import com.gorrashop.gorra_shop.service.AuthService;

import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {

        this.authService = authService;
    }

    // MOSTRAR FORMULARIO DE INICIO DE SESION

    @GetMapping("/login")
    public String showLogin() {

        return "login";
    }

    // MOSTRAR FORMULARIO DE REGISTRO

    @GetMapping("/register")
    public String showRegister(Model model) {

        model.addAttribute(
                "registerDto",
                new RegisterDto(
                        "", "", "", "", "", ""
                )
        );

        return "register";
    }

    // PROCESAR REGISTRO DE CLIENTES

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registerDto")
            RegisterDto registerDto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {

        // Verificar errores de validacion

        if (bindingResult.hasErrors()) {

            return "register";
        }

        try {

            // Registrar cliente

            authService.register(registerDto);

            // Mostrar mensaje de confirmacion

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Tu cuenta se ha creado correctamente. "
                    + "Ya puedes iniciar sesion."
            );

            return "redirect:/login";

        } catch (ConflictException ex) {

            bindingResult.rejectValue(
                    "email",
                    "register.email",
                    ex.getMessage()
            );

            return "register";
        }
    }
}


package com.gorrashop.gorra_shop.controller;

import java.security.Principal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import com.gorrashop.gorra_shop.model.User;
import com.gorrashop.gorra_shop.repository.UserRepository;

@Controller
@RequestMapping("/account")
public class AccountController {

    private final UserRepository userRepository;

    public AccountController(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public String showAccount(
            Principal principal,
            Model model
    ) {

        if (principal == null) {
            return "redirect:/login";
        }

        String email = principal.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                    )
                );

        DateTimeFormatter formatter =
                DateTimeFormatter
                    .ofPattern(
                        "dd/MM/yyyy",
                        Locale.forLanguageTag("es-MX")
                    )
                    .withZone(
                        ZoneId.of("America/Mexico_City")
                    );

        String memberSince = user.getCreatedAt() != null
                ? formatter.format(user.getCreatedAt())
                : "No disponible";

        model.addAttribute("accountName", user.getName());
        model.addAttribute("accountEmail", user.getEmail());
        model.addAttribute("accountPhone", user.getPhone());
        model.addAttribute("accountAddress", user.getAddress());
        model.addAttribute("memberSince", memberSince);

        return "account";
    }
}

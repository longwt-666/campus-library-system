package com.longwt.library.controller;

import com.longwt.library.dto.RegistrationForm;
import com.longwt.library.exception.BusinessException;
import com.longwt.library.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final UserService users;
    public AuthController(UserService users) { this.users = users; }
    @GetMapping("/login") public String login() { return "login"; }
    @GetMapping("/register")
    public String registerForm(Model model) { model.addAttribute("form", new RegistrationForm()); return "register"; }
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) return "register";
        try { users.register(form); }
        catch (BusinessException ex) { bindingResult.reject("registration.failed", ex.getMessage()); return "register"; }
        redirectAttributes.addFlashAttribute("success", "注册成功，请使用新账户登录");
        return "redirect:/login";
    }
}

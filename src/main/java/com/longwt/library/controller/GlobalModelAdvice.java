package com.longwt.library.controller;

import com.longwt.library.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class GlobalModelAdvice {
    private final UserService users; private final CartService cart;
    public GlobalModelAdvice(UserService users, CartService cart) { this.users = users; this.cart = cart; }
    @ModelAttribute("currentUsername")
    public String currentUsername(Authentication authentication) {
        return authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal()) ? null : authentication.getName();
    }
    @ModelAttribute("currentDisplayName")
    public String currentDisplayName(Authentication authentication) {
        String username = currentUsername(authentication);
        return username == null ? null : users.getByUsername(username).getDisplayName();
    }
    @ModelAttribute("cartCount")
    public long cartCount(Authentication authentication) {
        String username = currentUsername(authentication);
        return username == null ? 0 : cart.count(username);
    }
}

package com.longwt.library.controller;

import com.longwt.library.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    private final UserService users; private final OrderService orders; private final ActivityLogService logs;
    public AdminUserController(UserService users, OrderService orders, ActivityLogService logs) { this.users = users; this.orders = orders; this.logs = logs; }
    @GetMapping public String list(Model model) { model.addAttribute("users", users.findAll()); return "admin/users/list"; }
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        var user = users.getById(id); model.addAttribute("user", user);
        model.addAttribute("orders", orders.forUser(user.getUsername())); model.addAttribute("logs", logs.forUser(user.getUsername()));
        return "admin/users/detail";
    }
    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes flash) {
        var user = users.getById(id); users.setEnabled(id, !user.isEnabled());
        flash.addFlashAttribute("success", user.isEnabled() ? "账户已停用" : "账户已启用"); return "redirect:/admin/users";
    }
}

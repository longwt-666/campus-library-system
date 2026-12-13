package com.longwt.library.controller;

import com.longwt.library.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {
    private final StatsService stats; private final OrderService orders;
    public AdminDashboardController(StatsService stats, OrderService orders) { this.stats = stats; this.orders = orders; }
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", stats.build()); model.addAttribute("recentOrders", orders.recent());
        return "admin/dashboard";
    }
}

package com.longwt.library.controller;

import com.longwt.library.service.ActivityLogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/logs")
public class AdminLogController {
    private final ActivityLogService logs;
    public AdminLogController(ActivityLogService logs) { this.logs = logs; }
    @GetMapping public String list(Model model) { model.addAttribute("logs", logs.recent()); return "admin/logs"; }
}

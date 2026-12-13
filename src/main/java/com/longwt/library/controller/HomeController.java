package com.longwt.library.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String home() { return "redirect:/books"; }
    @GetMapping("/error/403")
    public String forbidden() { return "error/403"; }
}

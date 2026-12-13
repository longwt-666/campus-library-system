package com.longwt.library.controller;

import com.longwt.library.service.CartService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {
    private final CartService cart;
    public CartController(CartService cart) { this.cart = cart; }
    @GetMapping public String view(Authentication auth, Model model) { model.addAttribute("items", cart.items(auth.getName())); return "cart/view"; }
    @PostMapping("/add")
    public String add(@RequestParam Long bookId, @RequestParam(defaultValue = "1") int quantity, Authentication auth, RedirectAttributes flash) {
        cart.add(auth.getName(), bookId, quantity); flash.addFlashAttribute("success", "已加入借阅暂存架"); return "redirect:/cart";
    }
    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id, @RequestParam int quantity, Authentication auth, RedirectAttributes flash) {
        cart.update(auth.getName(), id, quantity); flash.addFlashAttribute("success", "借阅数量已更新"); return "redirect:/cart";
    }
    @PostMapping("/{id}/remove")
    public String remove(@PathVariable Long id, Authentication auth, RedirectAttributes flash) {
        cart.remove(auth.getName(), id); flash.addFlashAttribute("success", "已移出暂存架"); return "redirect:/cart";
    }
}

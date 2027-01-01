package com.longwt.library.controller;

import com.longwt.library.entity.BorrowOrder;
import com.longwt.library.service.OrderService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * AI辅助：读者借阅接口的请求处理部分由AI生成，并经浏览器流程核对。
 */
@Controller
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orders;
    public OrderController(OrderService orders) { this.orders = orders; }
    @GetMapping public String list(Authentication auth, Model model) { model.addAttribute("orders", orders.forUser(auth.getName())); return "orders/list"; }
    @PostMapping("/submit")
    public String submit(Authentication auth, RedirectAttributes flash) {
        BorrowOrder order = orders.submit(auth.getName());
        flash.addFlashAttribute("success", "借阅单提交成功，请等待管理员确认");
        return "redirect:/orders/" + order.getOrderNo();
    }
    @GetMapping("/{orderNo}")
    public String detail(@PathVariable String orderNo, Authentication auth, Model model) {
        model.addAttribute("order", orders.getForUser(orderNo, auth.getName())); return "orders/detail";
    }
    @PostMapping("/{orderNo}/cancel")
    public String cancel(@PathVariable String orderNo, Authentication auth, RedirectAttributes flash) {
        orders.cancel(orderNo, auth.getName(), false); flash.addFlashAttribute("success", "借阅单已取消，馆藏已释放"); return "redirect:/orders/" + orderNo;
    }
}

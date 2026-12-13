package com.longwt.library.controller;

import com.longwt.library.entity.OrderStatus;
import com.longwt.library.service.OrderService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {
    private final OrderService orders;
    public AdminOrderController(OrderService orders) { this.orders = orders; }
    @GetMapping
    public String list(@RequestParam(required = false) OrderStatus status, Model model) {
        model.addAttribute("orders", status == null ? orders.findAll() : orders.findAll().stream().filter(o -> o.getStatus() == status).toList());
        model.addAttribute("status", status); model.addAttribute("statuses", OrderStatus.values()); return "admin/orders/list";
    }
    @GetMapping("/{orderNo}")
    public String detail(@PathVariable String orderNo, Model model) { model.addAttribute("order", orders.getByOrderNo(orderNo)); return "admin/orders/detail"; }
    @PostMapping("/{orderNo}/confirm")
    public String confirm(@PathVariable String orderNo, Authentication auth, RedirectAttributes flash) {
        orders.confirm(orderNo, auth.getName()); flash.addFlashAttribute("success", "借阅已确认，通知状态已更新"); return "redirect:/admin/orders/" + orderNo;
    }
    @PostMapping("/{orderNo}/return")
    public String returnOrder(@PathVariable String orderNo, Authentication auth, RedirectAttributes flash) {
        orders.returnOrder(orderNo, auth.getName()); flash.addFlashAttribute("success", "归还完成，馆藏数量已恢复"); return "redirect:/admin/orders/" + orderNo;
    }
    @PostMapping("/{orderNo}/cancel")
    public String cancel(@PathVariable String orderNo, Authentication auth, RedirectAttributes flash) {
        orders.cancel(orderNo, auth.getName(), true); flash.addFlashAttribute("success", "借阅单已取消，馆藏已释放"); return "redirect:/admin/orders/" + orderNo;
    }
    @PostMapping("/{orderNo}/resend")
    public String resend(@PathVariable String orderNo, RedirectAttributes flash) {
        orders.resend(orderNo); flash.addFlashAttribute("success", "邮件发送操作已执行，请查看通知状态"); return "redirect:/admin/orders/" + orderNo;
    }
}

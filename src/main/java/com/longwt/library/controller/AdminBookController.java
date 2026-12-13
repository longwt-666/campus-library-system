package com.longwt.library.controller;

import com.longwt.library.dto.BookForm;
import com.longwt.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/books")
public class AdminBookController {
    private final BookService books;
    public AdminBookController(BookService books) { this.books = books; }
    @GetMapping public String list(Model model) { model.addAttribute("books", books.findAll()); return "admin/books/list"; }
    @GetMapping("/new")
    public String createForm(Model model) { model.addAttribute("form", new BookForm()); model.addAttribute("categories", books.findCategories()); return "admin/books/form"; }
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") BookForm form, BindingResult bindingResult, Model model, RedirectAttributes flash) {
        if (bindingResult.hasErrors()) { model.addAttribute("categories", books.findCategories()); return "admin/books/form"; }
        books.save(form); flash.addFlashAttribute("success", form.getId() == null ? "图书添加成功" : "图书信息已更新");
        return "redirect:/admin/books";
    }
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("form", books.toForm(books.getById(id))); model.addAttribute("categories", books.findCategories()); return "admin/books/form";
    }
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) { books.delete(id); flash.addFlashAttribute("success", "图书已删除（逻辑下架），历史借阅记录保留"); return "redirect:/admin/books"; }
    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes flash) { books.toggle(id); flash.addFlashAttribute("success", "上下架状态已更新"); return "redirect:/admin/books"; }
}

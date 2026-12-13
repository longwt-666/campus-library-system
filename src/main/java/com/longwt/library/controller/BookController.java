package com.longwt.library.controller;

import com.longwt.library.service.BookService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/books")
public class BookController {
    private final BookService books;
    public BookController(BookService books) { this.books = books; }
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("bookPage", books.search(keyword, categoryId, page));
        model.addAttribute("categories", books.findCategories());
        model.addAttribute("keyword", keyword); model.addAttribute("categoryId", categoryId);
        return "books/list";
    }
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Authentication authentication, Model model) {
        String username = authentication == null || "anonymousUser".equals(authentication.getPrincipal()) ? null : authentication.getName();
        model.addAttribute("book", books.getActive(id, username));
        return "books/detail";
    }
}

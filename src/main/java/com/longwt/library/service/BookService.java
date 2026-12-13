package com.longwt.library.service;

import com.longwt.library.dto.BookForm;
import com.longwt.library.entity.*;
import com.longwt.library.exception.BusinessException;
import com.longwt.library.repository.*;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

/**
 * AI辅助：Kimi生成检索与馆藏维护初稿；新增库存计算缺陷已在浏览器验收中发现并修复。
 */
@Service
public class BookService {
    private final BookRepository books;
    private final CategoryRepository categories;
    private final ActivityLogService logs;
    public BookService(BookRepository books, CategoryRepository categories, ActivityLogService logs) {
        this.books = books; this.categories = categories; this.logs = logs;
    }
    public Page<Book> search(String keyword, Long categoryId, int page) {
        Specification<Book> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("active")));
            if (keyword != null && !keyword.trim().isEmpty()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("author")), pattern), cb.like(cb.lower(root.get("isbn")), pattern)));
            }
            if (categoryId != null) predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return books.findAll(specification, PageRequest.of(Math.max(page, 0), 9, Sort.by(Sort.Direction.DESC, "createdAt")));
    }
    public Book getActive(Long id, String username) {
        Book book = books.findById(id).filter(Book::isActive).orElseThrow(() -> new BusinessException("图书不存在或已下架"));
        logs.record(username == null ? "anonymous" : username, ActivityType.BROWSE, book.getTitle(), "查看图书详情");
        return book;
    }
    public Book getById(Long id) { return books.findById(id).orElseThrow(() -> new BusinessException("图书不存在")); }
    public List<Book> findAll() { return books.findAll(Sort.by(Sort.Direction.DESC, "createdAt")); }
    public List<Category> findCategories() { return categories.findAll(Sort.by("name")); }
    @Transactional
    public Book save(BookForm form) {
        String isbn = form.getIsbn().trim();
        if ((form.getId() == null && books.existsByIsbn(isbn)) ||
                (form.getId() != null && books.existsByIsbnAndIdNot(isbn, form.getId()))) {
            throw new BusinessException("ISBN已存在");
        }
        Book book = form.getId() == null ? new Book() : getById(form.getId());
        int oldTotal = form.getId() == null ? 0 : book.getTotalCopies();
        // 新增图书从0册开始累加；编辑图书只调整总馆藏变化量，保留当前借出数量。
        int oldAvailable = form.getId() == null ? 0 : book.getAvailableCopies();
        int newAvailable = oldAvailable + form.getTotalCopies() - oldTotal;
        if (newAvailable < 0) throw new BusinessException("总馆藏不能小于当前已借出数量");
        book.setTitle(form.getTitle().trim()); book.setAuthor(form.getAuthor().trim()); book.setIsbn(isbn);
        book.setPublisher(form.getPublisher() == null ? "" : form.getPublisher().trim());
        book.setDescription(form.getDescription().trim()); book.setShelfLocation(form.getShelfLocation());
        book.setTotalCopies(form.getTotalCopies()); book.setAvailableCopies(newAvailable); book.setActive(form.isActive());
        Category category = categories.findById(form.getCategoryId()).orElseThrow(() -> new BusinessException("分类不存在"));
        book.setCategory(category);
        return books.save(book);
    }
    public BookForm toForm(Book book) {
        BookForm form = new BookForm();
        form.setId(book.getId()); form.setTitle(book.getTitle()); form.setAuthor(book.getAuthor()); form.setIsbn(book.getIsbn());
        form.setPublisher(book.getPublisher()); form.setDescription(book.getDescription()); form.setShelfLocation(book.getShelfLocation());
        form.setTotalCopies(book.getTotalCopies()); form.setCategoryId(book.getCategory().getId()); form.setActive(book.isActive());
        return form;
    }
    @Transactional public void delete(Long id) { Book book = getById(id); book.setActive(false); books.save(book); }
    @Transactional public void toggle(Long id) { Book book = getById(id); book.setActive(!book.isActive()); books.save(book); }
}

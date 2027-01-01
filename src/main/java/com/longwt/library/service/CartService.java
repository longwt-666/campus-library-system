package com.longwt.library.service;

import com.longwt.library.entity.*;
import com.longwt.library.exception.BusinessException;
import com.longwt.library.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * AI辅助：借阅暂存架数量与库存校验部分由AI生成，并经测试核对。
 */
@Service
public class CartService {
    private final CartItemRepository cart;
    private final BookRepository books;
    private final UserService users;
    public CartService(CartItemRepository cart, BookRepository books, UserService users) {
        this.cart = cart; this.books = books; this.users = users;
    }
    public List<CartItem> items(String username) { return cart.findDetailedByUsername(username); }
    public long count(String username) { return cart.countQuantityByUsername(username); }
    @Transactional
    public void add(String username, Long bookId, int quantity) {
        if (quantity < 1 || quantity > 2) throw new BusinessException("每种图书可暂存1—2册");
        Book book = books.findById(bookId).filter(Book::isActive).orElseThrow(() -> new BusinessException("图书不存在或已下架"));
        CartItem item = cart.findByUserUsernameAndBookId(username, bookId).orElseGet(() -> {
            CartItem created = new CartItem(); created.setUser(users.getByUsername(username)); created.setBook(book); created.setQuantity(0); return created;
        });
        int newQuantity = item.getQuantity() + quantity;
        if (newQuantity > 2) throw new BusinessException("同一种图书最多暂存2册");
        if (newQuantity > book.getAvailableCopies()) throw new BusinessException("可借馆藏不足");
        item.setQuantity(newQuantity); cart.save(item);
    }
    @Transactional
    public void update(String username, Long itemId, int quantity) {
        if (quantity < 1 || quantity > 2) throw new BusinessException("借阅数量须为1—2册");
        CartItem item = cart.findByIdAndUserUsername(itemId, username).orElseThrow(() -> new BusinessException("暂存记录不存在"));
        if (quantity > item.getBook().getAvailableCopies()) throw new BusinessException("可借馆藏不足");
        item.setQuantity(quantity); cart.save(item);
    }
    @Transactional
    public void remove(String username, Long itemId) {
        CartItem item = cart.findByIdAndUserUsername(itemId, username).orElseThrow(() -> new BusinessException("暂存记录不存在"));
        cart.delete(item);
    }
}

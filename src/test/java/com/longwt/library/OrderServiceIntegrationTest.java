package com.longwt.library;

import com.longwt.library.entity.*;
import com.longwt.library.exception.BusinessException;
import com.longwt.library.repository.*;
import com.longwt.library.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderServiceIntegrationTest {
    @Autowired OrderService orders;
    @Autowired CartService cart;
    @Autowired BookRepository books;
    @Autowired CategoryRepository categories;
    @Autowired UserAccountRepository users;
    @Autowired CartItemRepository cartItems;
    @Autowired PasswordEncoder encoder;
    private Book book;

    @BeforeEach
    void setUp() {
        UserAccount reader = new UserAccount();
        reader.setUsername("borrower"); reader.setDisplayName("借阅测试"); reader.setEmail("borrower@example.com");
        reader.setPassword(encoder.encode("TestPass!234")); reader.setRole(Role.READER); users.save(reader);
        Category category = categories.save(new Category("测试分类", "自动化测试"));
        book = new Book(); book.setTitle("测试驱动开发"); book.setAuthor("测试作者"); book.setIsbn("TEST-ISBN-001");
        book.setPublisher("测试出版社"); book.setDescription("用于验证借阅事务和库存变化的测试图书"); book.setShelfLocation("T-01");
        book.setCategory(category); book.setTotalCopies(2); book.setAvailableCopies(2); book.setActive(true); books.save(book);
    }

    @Test
    void completeBorrowingFlowRestoresStockAndClearsCart() {
        cart.add("borrower", book.getId(), 2);
        BorrowOrder order = orders.submit("borrower");
        assertEquals(0, books.findById(book.getId()).orElseThrow().getAvailableCopies());
        assertTrue(cart.items("borrower").isEmpty());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        orders.confirm(order.getOrderNo(), "admin");
        BorrowOrder confirmed = orders.getByOrderNo(order.getOrderNo());
        assertEquals(OrderStatus.BORROWING, confirmed.getStatus());
        assertEquals(NotificationStatus.NOT_CONFIGURED, confirmed.getNotificationStatus());
        orders.returnOrder(order.getOrderNo(), "admin");
        assertEquals(OrderStatus.RETURNED, orders.getByOrderNo(order.getOrderNo()).getStatus());
        assertEquals(2, books.findById(book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void cancellingPendingOrderReleasesReservedCopies() {
        cart.add("borrower", book.getId(), 1);
        BorrowOrder order = orders.submit("borrower");
        assertEquals(1, books.findById(book.getId()).orElseThrow().getAvailableCopies());
        orders.cancel(order.getOrderNo(), "borrower", false);
        assertEquals(OrderStatus.CANCELLED, orders.getByOrderNo(order.getOrderNo()).getStatus());
        assertEquals(2, books.findById(book.getId()).orElseThrow().getAvailableCopies());
    }

    @Test
    void readerCannotCancelAnotherUsersOrder() {
        cart.add("borrower", book.getId(), 1);
        BorrowOrder order = orders.submit("borrower");
        assertThrows(BusinessException.class, () -> orders.cancel(order.getOrderNo(), "otheruser", false));
    }

    @Test
    void cartRejectsQuantityAboveStock() {
        cart.add("borrower", book.getId(), 2);
        assertThrows(BusinessException.class, () -> cart.add("borrower", book.getId(), 1));
        assertEquals(2, cartItems.countQuantityByUsername("borrower"));
    }
}

package com.longwt.library.service;

import com.longwt.library.entity.*;
import com.longwt.library.exception.BusinessException;
import com.longwt.library.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * AI辅助：Kimi生成业务代码初稿；事务边界、库存锁定和状态流转已经自动化测试与浏览器验收核对。
 */
@Service
public class OrderService {
    private final BorrowOrderRepository orders;
    private final CartItemRepository cart;
    private final BookRepository books;
    private final UserService users;
    private final ActivityLogService logs;
    private final MailService mail;
    public OrderService(BorrowOrderRepository orders, CartItemRepository cart, BookRepository books,
                        UserService users, ActivityLogService logs, MailService mail) {
        this.orders = orders; this.cart = cart; this.books = books; this.users = users; this.logs = logs; this.mail = mail;
    }
    @Transactional
    public BorrowOrder submit(String username) {
        List<CartItem> cartItems = cart.findDetailedByUsername(username);
        if (cartItems.isEmpty()) throw new BusinessException("借阅暂存架为空");
        UserAccount user = users.getByUsername(username);
        BorrowOrder order = new BorrowOrder();
        order.setOrderNo("JY" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) +
                UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        order.setUser(user); order.setDueDate(LocalDate.now().plusDays(30));
        for (CartItem cartItem : cartItems) {
            Book book = books.findByIdForUpdate(cartItem.getBook().getId()).orElseThrow(() -> new BusinessException("图书不存在"));
            if (!book.isActive()) throw new BusinessException("《" + book.getTitle() + "》已下架");
            if (book.getAvailableCopies() < cartItem.getQuantity()) throw new BusinessException("《" + book.getTitle() + "》可借馆藏不足");
            book.setAvailableCopies(book.getAvailableCopies() - cartItem.getQuantity());
            BorrowItem item = new BorrowItem(); item.setBook(book); item.setBookTitleSnapshot(book.getTitle()); item.setQuantity(cartItem.getQuantity());
            order.addItem(item);
        }
        BorrowOrder saved = orders.save(order);
        cart.deleteAll(cartItems);
        logs.record(username, ActivityType.SUBMIT, "", "提交借阅单 " + saved.getOrderNo() + "，共" + saved.getTotalQuantity() + "册");
        return saved;
    }
    public List<BorrowOrder> forUser(String username) { return orders.findByUserUsernameOrderByCreatedAtDesc(username); }
    public BorrowOrder getForUser(String orderNo, String username) {
        return orders.findByOrderNoAndUserUsername(orderNo, username).orElseThrow(() -> new BusinessException("借阅单不存在"));
    }
    public BorrowOrder getByOrderNo(String orderNo) { return orders.findByOrderNo(orderNo).orElseThrow(() -> new BusinessException("借阅单不存在")); }
    public List<BorrowOrder> findAll() { return orders.findAll(Sort.by(Sort.Direction.DESC, "createdAt")); }
    public List<BorrowOrder> recent() { return orders.findTop8ByOrderByCreatedAtDesc(); }
    @Transactional
    public void cancel(String orderNo, String username, boolean administrator) {
        BorrowOrder order = administrator ? getByOrderNo(orderNo) : getForUser(orderNo, username);
        if (order.getStatus() != OrderStatus.PENDING) throw new BusinessException("只有待确认借阅单可以取消");
        restoreStock(order); order.setStatus(OrderStatus.CANCELLED); orders.save(order);
        logs.record(order.getUser().getUsername(), ActivityType.CANCEL, "", "取消借阅单 " + orderNo + (administrator ? "（由管理员操作）" : ""));
    }
    @Transactional
    public void confirm(String orderNo, String operator) {
        BorrowOrder order = getByOrderNo(orderNo);
        if (order.getStatus() != OrderStatus.PENDING) throw new BusinessException("该借阅单已处理，不能重复确认");
        order.setStatus(OrderStatus.BORROWING); order.setConfirmedAt(LocalDateTime.now());
        logs.record(order.getUser().getUsername(), ActivityType.CONFIRM, "", "管理员 " + operator + " 确认借阅单 " + orderNo);
        order.setNotificationStatus(mail.sendBorrowConfirmation(order)); orders.save(order);
    }
    @Transactional
    public void returnOrder(String orderNo, String operator) {
        BorrowOrder order = getByOrderNo(orderNo);
        if (order.getStatus() != OrderStatus.BORROWING) throw new BusinessException("只有借阅中的图书可以归还");
        restoreStock(order); order.setStatus(OrderStatus.RETURNED); order.setReturnedAt(LocalDateTime.now()); orders.save(order);
        logs.record(order.getUser().getUsername(), ActivityType.RETURN, "", "管理员 " + operator + " 办理归还，借阅单 " + orderNo);
    }
    @Transactional
    public void resend(String orderNo) {
        BorrowOrder order = getByOrderNo(orderNo);
        if (order.getStatus() != OrderStatus.BORROWING && order.getStatus() != OrderStatus.RETURNED) throw new BusinessException("该状态无需发送借阅确认");
        order.setNotificationStatus(mail.sendBorrowConfirmation(order)); orders.save(order);
    }
    private void restoreStock(BorrowOrder order) {
        for (BorrowItem item : order.getItems()) {
            Book book = books.findByIdForUpdate(item.getBook().getId()).orElseThrow(() -> new BusinessException("图书不存在"));
            book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + item.getQuantity()));
        }
    }
}

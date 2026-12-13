package com.longwt.library.service;

import com.longwt.library.dto.DashboardStats;
import com.longwt.library.entity.*;
import com.longwt.library.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI辅助：Kimi生成统计聚合初稿；图表数据已通过真实借阅流程和ECharts渲染检查。
 */
@Service
public class StatsService {
    private final BorrowOrderRepository orders;
    private final UserAccountRepository users;
    private final BookRepository books;
    public StatsService(BorrowOrderRepository orders, UserAccountRepository users, BookRepository books) {
        this.orders = orders; this.users = users; this.books = books;
    }
    @Transactional(readOnly = true)
    public DashboardStats build() {
        List<BorrowOrder> all = orders.findAll();
        List<String> trendLabels = new ArrayList<>(); List<Long> trendValues = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            trendLabels.add(day.format(DateTimeFormatter.ofPattern("MM-dd")));
            trendValues.add(all.stream().filter(o -> o.getCreatedAt().toLocalDate().equals(day)).count());
        }
        Map<String, Long> category = new LinkedHashMap<>(); Map<String, Long> popular = new HashMap<>();
        all.stream().filter(o -> o.getStatus() != OrderStatus.CANCELLED).forEach(order -> order.getItems().forEach(item -> {
            category.merge(item.getBook().getCategory().getName(), (long) item.getQuantity(), Long::sum);
            popular.merge(item.getBookTitleSnapshot(), (long) item.getQuantity(), Long::sum);
        }));
        Map<String, Long> top = popular.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
        Map<String, Long> statuses = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) statuses.put(status.getLabel(), all.stream().filter(o -> o.getStatus() == status).count());
        return new DashboardStats(users.countByRole(Role.READER), books.countByActiveTrue(), orders.countByStatus(OrderStatus.PENDING),
                orders.countByStatus(OrderStatus.BORROWING), trendLabels, trendValues,
                new ArrayList<>(category.keySet()), new ArrayList<>(category.values()),
                new ArrayList<>(top.keySet()), new ArrayList<>(top.values()), statuses);
    }
}

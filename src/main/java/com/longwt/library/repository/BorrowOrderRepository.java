package com.longwt.library.repository;

import com.longwt.library.entity.BorrowOrder;
import com.longwt.library.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BorrowOrderRepository extends JpaRepository<BorrowOrder, Long> {
    List<BorrowOrder> findByUserUsernameOrderByCreatedAtDesc(String username);
    Optional<BorrowOrder> findByOrderNo(String orderNo);
    Optional<BorrowOrder> findByOrderNoAndUserUsername(String orderNo, String username);
    long countByStatus(OrderStatus status);
    List<BorrowOrder> findTop8ByOrderByCreatedAtDesc();
}

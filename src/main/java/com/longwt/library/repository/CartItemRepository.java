package com.longwt.library.repository;

import com.longwt.library.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    @Query("select c from CartItem c join fetch c.book b left join fetch b.category where c.user.username = :username order by c.createdAt desc")
    List<CartItem> findDetailedByUsername(@Param("username") String username);
    Optional<CartItem> findByUserUsernameAndBookId(String username, Long bookId);
    Optional<CartItem> findByIdAndUserUsername(Long id, String username);
    void deleteByUserUsername(String username);
    @Query("select coalesce(sum(c.quantity), 0) from CartItem c where c.user.username = :username")
    long countQuantityByUsername(@Param("username") String username);
}

package com.longwt.library.repository;

import com.longwt.library.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findTop100ByOrderByCreatedAtDesc();
    List<ActivityLog> findTop50ByUsernameOrderByCreatedAtDesc(String username);
}

package com.longwt.library.service;

import com.longwt.library.entity.*;
import com.longwt.library.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ActivityLogService {
    private final ActivityLogRepository logs;
    public ActivityLogService(ActivityLogRepository logs) { this.logs = logs; }
    @Transactional(propagation = Propagation.REQUIRED)
    public void record(String username, ActivityType type, String bookTitle, String detail) {
        ActivityLog log = new ActivityLog(); log.setUsername(username); log.setType(type);
        log.setBookTitle(bookTitle == null ? "" : bookTitle); log.setDetail(detail); logs.save(log);
    }
    public List<ActivityLog> recent() { return logs.findTop100ByOrderByCreatedAtDesc(); }
    public List<ActivityLog> forUser(String username) { return logs.findTop50ByUsernameOrderByCreatedAtDesc(username); }
}

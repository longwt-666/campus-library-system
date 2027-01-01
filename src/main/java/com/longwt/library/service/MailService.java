package com.longwt.library.service;

import com.longwt.library.entity.*;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.*;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

/**
 * AI辅助：借阅确认邮件通知部分由AI生成，并经真实发送验证。
 */
@Service
public class MailService {
    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String from;
    public MailService(JavaMailSender mailSender, @Value("${app.mail.enabled:false}") boolean enabled,
                       @Value("${app.mail.from:}") String from) {
        this.mailSender = mailSender; this.enabled = enabled; this.from = from;
    }
    public NotificationStatus sendBorrowConfirmation(BorrowOrder order) {
        if (!enabled) {
            log.info("邮件功能未启用，借阅单 {} 仅记录通知状态", order.getOrderNo());
            return NotificationStatus.NOT_CONFIGURED;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from); message.setTo(order.getUser().getEmail());
            message.setSubject("【阅享校园】借阅确认通知 " + order.getOrderNo());
            String titles = order.getItems().stream().map(i -> i.getBookTitleSnapshot() + "×" + i.getQuantity()).collect(Collectors.joining("、"));
            message.setText(order.getUser().getDisplayName() + "，你好：\n\n你的借阅单已由管理员确认。\n" +
                    "借阅单号：" + order.getOrderNo() + "\n图书：" + titles + "\n应还日期：" + order.getDueDate() +
                    "\n\n请按时归还图书。\n阅享校园图书借阅系统");
            mailSender.send(message);
            return NotificationStatus.SENT;
        } catch (MailException ex) {
            log.error("借阅单 {} 邮件发送失败", order.getOrderNo(), ex);
            return NotificationStatus.FAILED;
        }
    }
}

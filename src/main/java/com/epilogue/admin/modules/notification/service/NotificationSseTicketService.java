package com.epilogue.admin.modules.notification.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 通知 SSE 短期票据注册表。
 *
 * <p>浏览器原生 EventSource 无法携带 Authorization 头，因此不能直接在 SSE 请求上做 Bearer 鉴权。
 * 本注册表提供与 {@code AiQueryTaskRegistry} 一致的安全范式：POST 接口在正常登录鉴权下签发一个
 * <b>短期、一次性、绑定用户</b> 的票据，SSE 的 URL 只携带该票据而非长期登录 token，
 * 避免 token 泄漏到网关日志、浏览器历史或被重放。</p>
 *
 * @author epilogue
 */
@Component
public class NotificationSseTicketService {

    private final ConcurrentHashMap<String, Ticket> tickets = new ConcurrentHashMap<>();

    /** 票据有效期，仅需覆盖「签发 → 建立 SSE 连接」的短暂窗口。 */
    @Value("${notification.sse.ticket-ttl-seconds:60}")
    private long ticketTtlSeconds;

    /**
     * 为登录用户签发一次性票据。
     *
     * @param userId 当前登录用户 ID（不可为 null）
     * @return 票据字符串
     */
    public String issue(Long userId) {
        if (userId == null) {
            throw new IllegalStateException("签发通知 SSE 票据需要登录用户");
        }
        String ticket = UUID.randomUUID().toString().replace("-", "");
        Instant now = Instant.now();
        tickets.put(ticket, new Ticket(userId, now.plus(Duration.ofSeconds(ticketTtlSeconds))));
        return ticket;
    }

    /**
     * 一次性消费票据：校验有效性并立即移除，返回绑定的 userId。
     *
     * @param ticket 票据字符串
     * @return 有效则返回 userId，无效/过期/已被消费则返回空
     */
    public Optional<Long> consume(String ticket) {
        if (ticket == null || ticket.isBlank()) {
            return Optional.empty();
        }
        Ticket removed = tickets.remove(ticket);
        if (removed == null || removed.isExpired()) {
            return Optional.empty();
        }
        return Optional.of(removed.userId());
    }

    @Scheduled(fixedDelayString = "${notification.sse.cleanup-interval-ms:60000}")
    public void cleanupExpiredTickets() {
        tickets.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    private record Ticket(Long userId, Instant expiresAt) {
        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }
}

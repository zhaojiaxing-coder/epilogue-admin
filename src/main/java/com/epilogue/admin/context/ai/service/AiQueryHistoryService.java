package com.epilogue.admin.context.ai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.context.ai.infrastructure.persistence.AiQueryHistoryPO;
import com.epilogue.admin.context.ai.infrastructure.persistence.mapper.AiQueryHistoryPOMapper;
import com.epilogue.admin.context.system.interfaces.dto.CommonPageQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * AI 查询历史服务
 *
 * @author epilogue
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiQueryHistoryService {

    private final AiQueryHistoryPOMapper historyMapper;

    @Value("${ai.history.retention-days:30}")
    private int retentionDays;

    public TableDataInfo listPage(CommonPageQuery query) {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<AiQueryHistoryPO> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(AiQueryHistoryPO::getUserId, userId);
        }
        wrapper.orderByDesc(AiQueryHistoryPO::getCreateTime);

        Page<AiQueryHistoryPO> result = historyMapper.selectPage(
                new Page<>(query.getPage(), query.getSize()), wrapper);
        return new TableDataInfo(result.getTotal(), result.getRecords());
    }

    public void delete(Long id) {
        historyMapper.deleteById(id);
    }

    public void clear() {
        Long userId = SecurityUtils.getUserId();
        LambdaQueryWrapper<AiQueryHistoryPO> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(AiQueryHistoryPO::getUserId, userId);
        }
        historyMapper.delete(wrapper);
    }

    /**
     * 定时清理过期历史记录
     */
    @Scheduled(cron = "${ai.history.cleanup-cron:0 0 3 * * ?}")
    public void cleanupExpiredHistory() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);
        LambdaQueryWrapper<AiQueryHistoryPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(AiQueryHistoryPO::getCreateTime, cutoff);
        long deleted = historyMapper.delete(wrapper);
        if (deleted > 0) {
            log.info("定时清理 AI 查询历史: 删除 {} 条记录 (保留 {} 天)", deleted, retentionDays);
        }
    }
}

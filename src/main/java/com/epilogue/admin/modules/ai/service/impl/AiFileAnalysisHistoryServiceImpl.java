package com.epilogue.admin.modules.ai.service.impl;

import com.epilogue.admin.modules.ai.service.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.foundation.CommonPageQuery;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.modules.ai.constant.AiHistoryStatus;
import com.epilogue.admin.modules.ai.runtime.AiMetricsService;
import com.epilogue.admin.modules.ai.mapper.AiFileAnalysisHistoryMapper;
import com.epilogue.admin.modules.ai.model.AiFileAnalysisHistory;
import com.epilogue.admin.modules.ai.service.AiFileAnalysisHistoryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI 文件分析历史服务实现。
 *
 * @author epilogue
 */
@Service
@RequiredArgsConstructor
public class AiFileAnalysisHistoryServiceImpl implements AiFileAnalysisHistoryService {

    private static final Logger log = LoggerFactory.getLogger(AiFileAnalysisHistoryServiceImpl.class);

    private final AiFileAnalysisHistoryMapper historyMapper;
    private final AiMetricsService metricsService;

    @Value("${ai.history.retention-days:30}")
    private int retentionDays;

    @Override
    public TableDataInfo listPage(CommonPageQuery query) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            log.warn("AI 文件分析历史列表访问缺少用户上下文，返回空结果");
            return new TableDataInfo(0, List.of());
        }
        LambdaQueryWrapper<AiFileAnalysisHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiFileAnalysisHistory::getUserId, userId);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(AiFileAnalysisHistory::getFileName, query.getKeyword())
                    .or()
                    .like(AiFileAnalysisHistory::getSummary, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(AiFileAnalysisHistory::getStatus, AiHistoryStatus.fromOperationStatus(query.getStatus()));
        }
        wrapper.orderByDesc(AiFileAnalysisHistory::getCreateTime);

        Page<AiFileAnalysisHistory> result = historyMapper.selectPage(
                new Page<>(query.getPage(), query.getSize()), wrapper);
        return new TableDataInfo(result.getTotal(), result.getRecords());
    }

    @Override
    public void delete(Long id) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            metricsService.recordHistoryAccessDenied(id);
            log.warn("AI 文件分析历史删除缺少用户上下文: id={}", id);
            return;
        }
        LambdaQueryWrapper<AiFileAnalysisHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiFileAnalysisHistory::getId, id);
        wrapper.eq(AiFileAnalysisHistory::getUserId, userId);
        long deleted = historyMapper.delete(wrapper);
        if (deleted == 0) {
            metricsService.recordHistoryAccessDenied(id);
            log.warn("AI 文件分析历史删除被拒绝或记录不存在: id={}, userId={}", id, userId);
        }
    }

    @Override
    public void clear() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            log.warn("AI 文件分析历史清空缺少用户上下文，已拒绝执行");
            return;
        }
        LambdaQueryWrapper<AiFileAnalysisHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiFileAnalysisHistory::getUserId, userId);
        historyMapper.delete(wrapper);
    }

    /**
     * 定时清理过期文件分析历史记录。
     */
    @Scheduled(cron = "${ai.history.cleanup-cron:0 0 3 * * ?}")
    public void cleanupExpiredHistory() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);
        LambdaQueryWrapper<AiFileAnalysisHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(AiFileAnalysisHistory::getCreateTime, cutoff);
        long deleted = historyMapper.delete(wrapper);
        if (deleted > 0) {
            log.info("定时清理 AI 文件分析历史: 删除 {} 条记录 (保留 {} 天)", deleted, retentionDays);
        }
    }
}

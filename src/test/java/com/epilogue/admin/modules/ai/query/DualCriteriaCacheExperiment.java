package com.epilogue.admin.modules.ai.query;

import com.epilogue.admin.modules.ai.query.structure.IntentSkeletonExtractor;
import com.epilogue.admin.modules.ai.query.structure.QuerySkeleton;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 双判据语义缓存对比实验。
 *
 * <p>读取自建中文标注集（docs/experiment/labeled-queries.csv），对每个查询对：
 * - 基线（仅判据一 / 纯向量缓存）：模拟为"语义相近即命中"（同义对与陷阱对向量都高度相似，故基线全部判命中）；
 * - 本文双判据：在向量相似的前提下，用判据二结构一致性精确校验。
 * 统计两者的误命中率、命中率、准确率、F1，输出对比表。</p>
 *
 * <p>说明：本实验聚焦判据二的判别效果，不依赖真实 embedding/pgvector 环境
 * （同义对与陷阱对在向量空间均高度相似是本问题的前提，基线因此对两类都判命中）。
 * 真实端到端命中率/延迟/成本需在部署环境另行采集，见论文第6章。</p>
 */
class DualCriteriaCacheExperiment {

    private final IntentSkeletonExtractor extractor = new IntentSkeletonExtractor();

    private record Pair(String type, String a, String b, boolean shouldHit) {
    }

    @Test
    @DisplayName("对比实验：双判据 vs 纯向量基线（误命中率/命中率/准确率/F1）")
    void runExperiment() throws Exception {
        List<Pair> pairs = loadPairs();
        assertTrue(pairs.size() >= 10, "标注集应至少包含 10 对");

        DualCriteriaMatcher matcher = new DualCriteriaMatcher();
        matcher.setTheta2(0.6);
        matcher.setWeights(0.35, 0.45, 0.20);

        // 混淆矩阵：baseline 与 dual 各一套。正类=“应命中”。
        int[] base = new int[4]; // tp fp tn fn
        int[] dual = new int[4];

        for (Pair p : pairs) {
            QuerySkeleton skA = extractor.extract(p.a()).skeleton();
            QuerySkeleton skB = extractor.extract(p.b()).skeleton();

            // 基线：语义相近即命中 —— 同义对与陷阱对向量都高相似 → 判命中；无关对向量不相似 → 判不命中
            boolean baseHit = !"无关".equals(p.type());
            // 双判据：结构一致性校验
            boolean dualHit = matcher.isHit(0.95, skA, skB);

            tally(base, baseHit, p.shouldHit());
            tally(dual, dualHit, p.shouldHit());
        }

        System.out.println("\n================ 双判据语义缓存对比实验 ================");
        System.out.printf("标注对数: %d%n", pairs.size());
        printMetrics("纯向量基线", base);
        printMetrics("双判据(本文)", dual);
        System.out.println("======================================================\n");

        // 断言：双判据的误命中率(FP率)应低于基线（核心结论）
        double baseFpr = fpr(base);
        double dualFpr = fpr(dual);
        assertTrue(dualFpr < baseFpr,
                String.format("双判据误命中率(%.3f)应低于基线(%.3f)", dualFpr, baseFpr));
    }

    private void tally(int[] m, boolean predictedHit, boolean shouldHit) {
        if (predictedHit && shouldHit) m[0]++;        // TP
        else if (predictedHit) m[1]++;                // FP（误命中）
        else if (!shouldHit) m[2]++;                  // TN
        else m[3]++;                                  // FN（漏命中）
    }

    private double fpr(int[] m) {
        int fp = m[1], tn = m[2];
        return (fp + tn) == 0 ? 0 : (double) fp / (fp + tn);
    }

    private void printMetrics(String name, int[] m) {
        int tp = m[0], fp = m[1], tn = m[2], fn = m[3];
        int total = tp + fp + tn + fn;
        double acc = total == 0 ? 0 : (double) (tp + tn) / total;
        double precision = (tp + fp) == 0 ? 0 : (double) tp / (tp + fp);
        double recall = (tp + fn) == 0 ? 0 : (double) tp / (tp + fn);
        double f1 = (precision + recall) == 0 ? 0 : 2 * precision * recall / (precision + recall);
        double misHitRate = (fp + tn) == 0 ? 0 : (double) fp / (fp + tn);
        System.out.printf("%-12s | 误命中率=%.3f 命中率(召回)=%.3f 准确率=%.3f 精确率=%.3f F1=%.3f | TP=%d FP=%d TN=%d FN=%d%n",
                name, misHitRate, recall, acc, precision, f1, tp, fp, tn, fn);
    }

    private List<Pair> loadPairs() throws Exception {
        List<Pair> pairs = new ArrayList<>();
        // 从项目 docs 目录读取（相对工作目录）
        Path csv = Path.of("docs/experiment/labeled-queries.csv");
        List<String> lines;
        if (Files.exists(csv)) {
            lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
        } else {
            // 兜底：从 classpath 读取（若将来放入 resources）
            try (InputStream in = getClass().getResourceAsStream("/experiment/labeled-queries.csv")) {
                if (in == null) return pairs;
                lines = new ArrayList<>();
                try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                    String l;
                    while ((l = r.readLine()) != null) lines.add(l);
                }
            }
        }
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("#") || line.startsWith("类型")) continue;
            String[] c = line.split(",");
            if (c.length < 4) continue;
            pairs.add(new Pair(c[0].trim(), c[1].trim(), c[2].trim(), "HIT".equalsIgnoreCase(c[3].trim())));
        }
        return pairs;
    }
}

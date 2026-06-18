package com.epilogue.admin.modules.ai.infrastructure.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * 图片压缩工具 — 上传前压缩以减少 API 调用成本
 *
 * @author epilogue
 */
public final class ImageCompressionUtil {

    private static final Logger log = LoggerFactory.getLogger(ImageCompressionUtil.class);
    private static final int MAX_LONG_EDGE = 2048;
    private static final float JPEG_QUALITY = 0.85f;

    private ImageCompressionUtil() {
    }

    /**
     * 压缩图片，长边超过 MAX_LONG_EDGE 时等比缩放
     * @param imageBytes 原始图片字节
     * @param mimeType 图片 MIME 类型
     * @return 压缩后的图片字节
     */
    public static byte[] compress(byte[] imageBytes, String mimeType) {
        try {
            BufferedImage original = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (original == null) {
                log.warn("无法读取图片，使用原始数据");
                return imageBytes;
            }

            int width = original.getWidth();
            int height = original.getHeight();

            // 无需压缩
            if (width <= MAX_LONG_EDGE && height <= MAX_LONG_EDGE) {
                return imageBytes;
            }

            // 等比缩放
            double scale = (double) MAX_LONG_EDGE / Math.max(width, height);
            int newWidth = (int) (width * scale);
            int newHeight = (int) (height * scale);

            BufferedImage resized = new BufferedImage(newWidth, newHeight,
                    original.getType() == BufferedImage.TYPE_CUSTOM
                            ? BufferedImage.TYPE_INT_RGB : original.getType());
            Graphics2D g = resized.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(original, 0, 0, newWidth, newHeight, null);
            g.dispose();

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            // 统一输出为 JPEG（压缩率高）
            ImageIO.write(resized, "jpeg", output);

            byte[] compressed = output.toByteArray();
            log.info("图片压缩: {}x{} → {}x{}, {}KB → {}KB",
                    width, height, newWidth, newHeight,
                    imageBytes.length / 1024, compressed.length / 1024);
            return compressed;
        } catch (IOException e) {
            log.warn("图片压缩失败，使用原始数据: {}", e.getMessage());
            return imageBytes;
        }
    }
}

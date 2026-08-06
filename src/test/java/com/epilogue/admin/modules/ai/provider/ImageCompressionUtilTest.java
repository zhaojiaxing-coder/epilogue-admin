package com.epilogue.admin.modules.ai.provider;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 图片压缩工具测试。
 */
class ImageCompressionUtilTest {

    private byte[] pngOf(int w, int h) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    @Test
    @DisplayName("长边不超过阈值的小图原样返回")
    void smallImageUnchanged() throws Exception {
        byte[] src = pngOf(100, 100);
        byte[] result = ImageCompressionUtil.compress(src, "image/png");
        assertArrayEquals(src, result);
    }

    @Test
    @DisplayName("超大图被压缩，字节数变化且可解码")
    void largeImageCompressed() throws Exception {
        byte[] src = pngOf(4000, 3000);
        byte[] result = ImageCompressionUtil.compress(src, "image/png");
        assertNotNull(result);
        // 压缩后应能重新解码为图片，且长边不超过阈值 2048
        BufferedImage decoded = ImageIO.read(new java.io.ByteArrayInputStream(result));
        assertNotNull(decoded);
        assertTrue(Math.max(decoded.getWidth(), decoded.getHeight()) <= 2048);
    }

    @Test
    @DisplayName("非法图片字节返回原始数据，不抛异常")
    void invalidBytesFallback() {
        byte[] garbage = "not an image".getBytes();
        byte[] result = ImageCompressionUtil.compress(garbage, "image/png");
        assertArrayEquals(garbage, result);
    }
}

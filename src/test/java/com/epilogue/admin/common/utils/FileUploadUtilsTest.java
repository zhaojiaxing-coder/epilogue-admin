package com.epilogue.admin.common.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertThrows;

class FileUploadUtilsTest {

    @Test
    @DisplayName("文件上传拒绝不在白名单内的扩展名")
    void rejectUnsupportedExtension() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "shell.jsp",
                "text/plain",
                "danger".getBytes()
        );

        assertThrows(IllegalArgumentException.class, () -> FileUploadUtils.uploadWithMeta(file));
    }

    @Test
    @DisplayName("文件上传拒绝不在白名单内的MIME类型")
    void rejectUnsupportedContentType() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "image.png",
                "application/octet-stream",
                "fake".getBytes()
        );

        assertThrows(IllegalArgumentException.class, () -> FileUploadUtils.uploadWithMeta(file));
    }
}

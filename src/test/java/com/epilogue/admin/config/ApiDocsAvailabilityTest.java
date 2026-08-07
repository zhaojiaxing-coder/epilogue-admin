package com.epilogue.admin.config;

import com.epilogue.admin.common.security.TokenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Knife4j / SpringDoc API 文档可用性测试。
 *
 * <p>验证在当前 Spring Boot 版本下 OpenAPI 文档端点能正常生成并返回合法内容，
 * 确保 /doc.html 文档页背后的数据源可用。</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class ApiDocsAvailabilityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TokenService tokenService;

    @Test
    @DisplayName("OpenAPI 文档端点返回合法 JSON（含标题与路径）")
    void openApiDocsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value("Epilogue Admin API"))
                .andExpect(jsonPath("$.paths").isMap());
    }

    @Test
    @DisplayName("文档包含已注册的业务接口（如登录、注册）")
    void docsContainBusinessApis() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/login']").exists())
                .andExpect(jsonPath("$.paths['/api/register']").exists());
    }
}

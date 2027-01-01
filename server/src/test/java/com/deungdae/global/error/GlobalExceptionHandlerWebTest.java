package com.deungdae.global.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 실제 HTTP 요청 흐름에서 Spring이 알맞은 예외 처리기를 고르는지 확인한다.
 * 테스트 전용 컨트롤러 하나만 띄워서 빠르게 실행된다.
 */
@WebMvcTest(GlobalExceptionHandlerWebTest.TestController.class)
@Import(GlobalExceptionHandlerWebTest.TestController.class)
class GlobalExceptionHandlerWebTest {

    @RestController
    public static class TestController {

        @PostMapping("/test/echo")
        public String echo(@RequestBody Map<String, Object> body) {
            return "ok";
        }

        @GetMapping("/test/items/{id}")
        public String item(@PathVariable Long id) {
            return "ok";
        }
    }

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("깨진 JSON을 보내면 400과 공통 에러 형식으로 응답한다")
    void malformedJson() throws Exception {
        mockMvc.perform(post("/test/echo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ 깨진 json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("common01"))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("경로 변수 타입이 맞지 않으면 400으로 응답한다")
    void typeMismatch() throws Exception {
        mockMvc.perform(get("/test/items/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("common01"));
    }

    @Test
    @DisplayName("지원하지 않는 메서드로 요청하면 405와 Allow 헤더로 응답한다")
    void methodNotAllowed() throws Exception {
        mockMvc.perform(delete("/test/echo"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "POST"))
                .andExpect(jsonPath("$.code").value("common03"))
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    @DisplayName("JSON이 아닌 형식으로 보내면 415로 응답한다")
    void unsupportedMediaType() throws Exception {
        mockMvc.perform(post("/test/echo")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hello"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("common04"));
    }
}

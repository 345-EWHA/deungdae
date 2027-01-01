package com.deungdae.global.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Map;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.*;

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

        @GetMapping("/test/header")
        public String header(@RequestHeader("X-Token") String token) {
            return "ok";
        }

        @GetMapping("/test/size")
        public String size(@RequestParam @Min(1) int size) {
            return "ok";
        }

        @GetMapping("/test/json")
        public Map<String, String> json() {
            return Map.of("result", "ok");
        }

        // 반환값 제약 위반: 빈 문자열을 돌려주지만 @NotBlank가 붙어 있음 (서버 버그 상황)
        @GetMapping("/test/invalid-return")
        public @NotBlank String invalidReturn() {
            return "";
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
    @DisplayName("필수 헤더가 없으면 400으로 응답한다")
    void missingHeader() throws Exception {
        mockMvc.perform(get("/test/header"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("common01"));
    }

    @Test
    @DisplayName("파라미터 제약을 어기면 400과 파라미터별 실패 이유를 돌려준다")
    void parameterConstraintViolation() throws Exception {
        mockMvc.perform(get("/test/size").param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("common01"))
                .andExpect(jsonPath("$.details.size").exists());
    }

    @Test
    @DisplayName("제공할 수 없는 응답 형식을 요청해도 406과 공통 에러 형식(JSON)으로 응답한다")
    void notAcceptable() throws Exception {
        mockMvc.perform(get("/test/json").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("common05"))
                .andExpect(jsonPath("$.status").value(406));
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

    @Test
    @DisplayName("반환값 제약을 어기면 500과 공통 에러 형식으로 응답하고 details는 비운다")
    void returnValueConstraintViolation() throws Exception {
        mockMvc.perform(get("/test/invalid-return"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("common99"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.details").isEmpty());
    }
}

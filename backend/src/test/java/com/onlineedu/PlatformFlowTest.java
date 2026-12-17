package com.onlineedu;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PlatformFlowTest {
    private static final String COURSE = "/api/courses/CS101";
    private static final Map<String, Object> CLASS_INFO = Map.of(
            "courseId", "CS101", "courseName", "软件工程", "courseType", "必修",
            "credit", 2, "hours", 32, "semester", "2026秋");
    private final String password = UUID.randomUUID().toString().substring(0, 16);
    @Autowired MockMvc web;
    @Autowired ObjectMapper json;
    private String teacher;
    private String student;

    private JsonNode call(MockHttpServletRequestBuilder request, String token, Object body, int expected)
            throws Exception {
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(body));
        }
        byte[] bytes = web.perform(request).andExpect(status().is(expected))
                .andReturn().getResponse().getContentAsByteArray();
        JsonNode response = json.readTree(bytes);
        assertThat(response.required("code").asInt()).isEqualTo(expected == 200 ? 0 : expected);
        if (expected != 200) {
            assertThat(response.required("message").asText()).isNotBlank();
        }
        return response.required("data");
    }

    private String registerTeacher(String id) throws Exception {
        call(post("/api/auth/teacher/register"), null, Map.of(
                "teacherId", id, "name", "示例教师", "department", "计算机", "gender", "其他",
                "password", password), 200);
        return login(id);
    }

    private String login(String account) throws Exception {
        return call(post("/api/auth/login"), null, Map.of("account", account, "password", password), 200)
                .required("token").asText();
    }

    @BeforeEach
    void prepare() throws Exception {
        teacher = registerTeacher("T100");
        call(post("/api/auth/student/register"), null, Map.of(
                "studentId", "S100", "name", "示例学生", "gender", "其他", "major", "软件工程",
                "className", "一班", "enrollYear", 2024, "password", password), 200);
        student = login("S100");
        call(post("/api/courses"), teacher, CLASS_INFO, 200);
    }

    private void enroll(int expected) throws Exception {
        call(post("/api/enrollments"), student, Map.of("courseId", "CS101"), expected);
    }

    private JsonNode record(String token, String mark, int expected) throws Exception {
        return call(post("/api/scores"), token, Map.of(
                "studentId", "S100", "courseId", "CS101", "score", new BigDecimal(mark),
                "examType", "期末", "examTime", "2026-06-01 10:00:00"), expected);
    }

    @Test
    void selectionAndGradingShareOneRecord() throws Exception {
        assertThat(call(get("/api/courses").param("keyword", "软件"), null, null, 200).size()).isOne();
        enroll(200);
        enroll(400);
        assertThat(call(get("/api/enrollments/mine"), student, null, 200).size()).isOne();
        JsonNode pending = call(get("/api/scores/course/CS101"), teacher, null, 200).get(0);
        assertThat(pending.required("score").isNull()).isTrue();
        assertThat(record(teacher, "0", 200).required("score").asInt()).isZero();
        JsonNode result = record(teacher, "100", 200);
        assertThat(result.get("scoreId")).isEqualTo(pending.get("scoreId"));
        JsonNode transcript = call(get("/api/scores/mine"), student, null, 200);
        assertThat(transcript.size()).isOne();
        assertThat(transcript.get(0).get("score").asInt()).isEqualTo(100);
        call(delete(COURSE), teacher, null, 400);
    }

    @Test
    void authenticationAndCourseOwnershipAreSeparateChecks() throws Exception {
        call(post("/api/auth/login"), null, Map.of("account", "S100", "password", "wrong"), 401);
        call(get("/api/scores/mine"), null, null, 401);
        call(get("/api/scores/mine"), "invalid", null, 401);
        call(get("/api/courses/mine/teaching"), student, null, 403);
        call(get("/api/scores/student/S999/course/CS101"), student, null, 403);
        String otherTeacher = registerTeacher("T101");
        call(put(COURSE), otherTeacher, CLASS_INFO, 403);
        call(delete(COURSE), otherTeacher, null, 403);
        record(otherTeacher, "90", 403);
    }

    @Test
    void closedCourseIsNotSelectable() throws Exception {
        call(patch(COURSE + "/status"), teacher, Map.of("status", 0), 200);
        assertThat(call(get("/api/courses"), null, null, 200).size()).isZero();
        enroll(400);
        call(get(COURSE), null, null, 404);
        call(get(COURSE), student, null, 404);
        call(get(COURSE), teacher, null, 200);
        call(delete(COURSE), teacher, null, 200);
        call(get(COURSE), null, null, 404);
    }

    @Test
    void existingEnrollmentStillHasReadAccessAfterClosure() throws Exception {
        enroll(200);
        call(patch(COURSE + "/status"), teacher, Map.of("status", 0), 200);
        call(get(COURSE), student, null, 200);
        call(get(COURSE), null, null, 404);
        call(get(COURSE), registerTeacher("T102"), null, 404);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "100.01", "50.001"})
    void invalidGradesLeaveTheExistingGradeIntact(String invalid) throws Exception {
        enroll(200);
        record(teacher, "88.50", 200);
        record(teacher, invalid, 400);
        JsonNode result = call(get("/api/scores/mine"), student, null, 200).get(0);
        assertThat(result.get("score").asDouble()).isEqualTo(88.5);
    }
}

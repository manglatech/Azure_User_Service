package com.demo.users.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.security.api-key=test-api-key")
class UserControllerTest {

    private static final String TEST_API_KEY = "test-api-key";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listUsersReturnsDbSeededUsers() throws Exception {
        mockMvc.perform(get("/api/users").header("X-API-Key", TEST_API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(5))
                .andExpect(jsonPath("$.users[0].name").value("Alice Johnson"))
                .andExpect(jsonPath("$.users[4].email").value("eva.martinez@example.com"));
    }

    @Test
    void createUserReturns201WithNewUser() throws Exception {
        mockMvc.perform(post("/api/users")
                        .header("X-API-Key", TEST_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Frank Castle\",\"email\":\"frank.castle@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Frank Castle"))
                .andExpect(jsonPath("$.email").value("frank.castle@example.com"));
    }

    @Test
    void updateUserReturns200WithUpdatedUser() throws Exception {
        mockMvc.perform(put("/api/users/1")
                        .header("X-API-Key", TEST_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice Updated\",\"email\":\"alice.updated@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice Updated"))
                .andExpect(jsonPath("$.email").value("alice.updated@example.com"));
    }

    @Test
    void updateNonExistentUserReturns404() throws Exception {
        mockMvc.perform(put("/api/users/9999")
                        .header("X-API-Key", TEST_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ghost\",\"email\":\"ghost@example.com\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void requestWithoutApiKeyIsRejected() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithWrongApiKeyIsRejected() throws Exception {
        mockMvc.perform(get("/api/users").header("X-API-Key", "wrong-key"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void healthIsUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}

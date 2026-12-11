package com.preppilot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PrepPilotIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void fullSidekickWorkflow() throws Exception {
        // 1. Register new user
        String registerJson = """
                {
                  "fullName": "Test Student",
                  "email": "teststudent@preppilot.ai",
                  "password": "Password123!",
                  "targetRole": "Backend Engineer",
                  "weeklyHours": 12
                }
                """;

        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String token = objectMapper.readTree(regRes.getResponse().getContentAsString()).get("token").asText();

        // 2. Create Sidekick session
        MvcResult sessRes = mockMvc.perform(post("/api/sidekick/sessions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Session 1\"}"))
                .andExpect(status().isOk())
                .andReturn();

        Long sessionId = objectMapper.readTree(sessRes.getResponse().getContentAsString()).get("id").asLong();

        // 3. Send chat message -> should extract memory & return clarification questions
        mockMvc.perform(post("/api/sidekick/chat")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionId\":" + sessionId + ",\"message\":\"I am weak in Dynamic Programming, please help me plan.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sender").value("AGENT"))
                .andExpect(jsonPath("$.toolInvoked").isNotEmpty());

        // 4. Submit feedback TOO_HARD -> adapts pace to LIGHT
        mockMvc.perform(post("/api/feedback")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sessionId\":" + sessionId + ",\"feedbackType\":\"TOO_HARD\",\"comment\":\"Slow down\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adaptationApplied").isNotEmpty());

        // 5. Verify dashboard overview & Session 1 vs 5 comparison
        mockMvc.perform(get("/api/dashboard/overview")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preferredPace").value("LIGHT"));

        mockMvc.perform(get("/api/dashboard/comparison")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.session5.memoriesUsed").isNumber());
    }
}

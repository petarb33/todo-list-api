package com.petarb.todolist.integration;

import com.petarb.todolist.dto.RegisterRequest;
import com.petarb.todolist.dto.TaskRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TaskControllerIntegrationTest extends AbstractIntegrationTest {

    private String token;

    @BeforeEach
    void registerUser() throws Exception {
        token = registerAndGetToken("owner-" + System.nanoTime() + "@example.com");
    }

    private String registerAndGetToken(String email) throws Exception {
        RegisterRequest request = new RegisterRequest(email, "password123");

        MvcResult result = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private Long createTask(String bearerToken, String title, String description) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/task")
                        .header("Authorization", "Bearer " + bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TaskRequest(title, description))))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void createTask_returnsCreatedTask() throws Exception {
        TaskRequest request = new TaskRequest("Buy milk", "2 litres");

        mockMvc.perform(post("/api/task")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Buy milk"))
                .andExpect(jsonPath("$.description").value("2 litres"));
    }

    @Test
    void createTask_withDuplicateTitleForSameUser_returns409() throws Exception {
        createTask(token, "Buy milk", "2 litres");

        mockMvc.perform(post("/api/task")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TaskRequest("Buy milk", "2 litres"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Task Already Exists"));
    }

    @Test
    void getTasks_returnsOnlyCallersTasks() throws Exception {
        createTask(token, "Buy milk", "2 litres");

        String otherToken = registerAndGetToken("other-" + System.nanoTime() + "@example.com");
        createTask(otherToken, "Other's task", "not mine");

        mockMvc.perform(get("/api/task")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Buy milk"));
    }

    @Test
    void updateTask_asOwner_updatesTitleAndDescription() throws Exception {
        Long taskId = createTask(token, "Buy milk", "2 litres");

        mockMvc.perform(put("/api/task/{id}", taskId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TaskRequest("Buy oat milk", "2 litres, oat"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Buy oat milk"))
                .andExpect(jsonPath("$.description").value("2 litres, oat"));
    }

    @Test
    void updateTask_asNonOwner_returns403() throws Exception {
        Long taskId = createTask(token, "Buy milk", "2 litres");
        String otherToken = registerAndGetToken("other-" + System.nanoTime() + "@example.com");

        mockMvc.perform(put("/api/task/{id}", taskId)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TaskRequest("Hijacked", "nope"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Task Owner Error"));
    }

    @Test
    void updateTask_withUnknownId_returns404() throws Exception {
        mockMvc.perform(put("/api/task/{id}", 999_999L)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TaskRequest("Buy milk", "2 litres"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Task Not Found"));
    }

    @Test
    void deleteTask_asOwner_removesTaskFromSubsequentList() throws Exception {
        Long taskId = createTask(token, "Buy milk", "2 litres");

        mockMvc.perform(delete("/api/task/{id}", taskId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/task")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void taskEndpoints_withoutAuthorizationHeader_return401() throws Exception {
        mockMvc.perform(get("/api/task"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }
}

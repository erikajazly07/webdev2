package com.webdev2.tasktracker;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webdev2.tasktracker.repository.TaskItemRepository;
import com.webdev2.tasktracker.repository.TaskTransferRepository;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TaskTrackerF4IntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskItemRepository taskRepository;

    @Autowired
    private TaskTransferRepository taskTransferRepository;

    private String fetchCsrfToken(MockHttpSession session) throws Exception {
        MvcResult res = mockMvc.perform(get("/api/auth/csrf").session(session))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    private MockHttpSession loginAs(String username, String password) throws Exception {
        MockHttpSession session = new MockHttpSession();
        String csrf = fetchCsrfToken(session);
        String payload = objectMapper.writeValueAsString(
                java.util.Map.of("username", username, "password", password)
        );
        mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true));
        return session;
    }

    @Test
    @Order(1)
    void anonymousProtectedReadReturns401() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(2)
    void invalidCredentialsReturn401() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String csrf = fetchCsrfToken(session);
        mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"erika_dev\",\"password\":\"WrongPass!\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(3)
    void readerCanReadButCannotMutateEvenWithValidCsrf() throws Exception {
        MockHttpSession readerSession = loginAs("viewer_student", "TaskPass#2026");

        mockMvc.perform(get("/api/projects").session(readerSession))
                .andExpect(status().isOk());

        String csrf = fetchCsrfToken(readerSession);
        mockMvc.perform(post("/api/projects")
                        .session(readerSession)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectName\":\"Blocked Reader Project\",\"ownerId\":1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(4)
    void managerMutationWithoutCsrfTokenReturns403() throws Exception {
        MockHttpSession mgrSession = loginAs("erika_dev", "TaskPass#2026");

        mockMvc.perform(post("/api/projects")
                        .session(mgrSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectName\":\"Missing CSRF Project\",\"ownerId\":1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(5)
    void managerFullCrudAndAtomicTransferRollbackAndCommit() throws Exception {
        MockHttpSession mgrSession = loginAs("erika_dev", "TaskPass#2026");
        String csrf = fetchCsrfToken(mgrSession);

        // Create two temporary projects
        MvcResult p1Res = mockMvc.perform(post("/api/projects")
                        .session(mgrSession)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectName\":\"CI Source Project F4\",\"ownerId\":1}"))
                .andExpect(status().isCreated())
                .andReturn();
        long sourceProjId = objectMapper.readTree(p1Res.getResponse().getContentAsString()).get("id").asLong();

        MvcResult p2Res = mockMvc.perform(post("/api/projects")
                        .session(mgrSession)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectName\":\"CI Target Project F4\",\"ownerId\":1}"))
                .andExpect(status().isCreated())
                .andReturn();
        long targetProjId = objectMapper.readTree(p2Res.getResponse().getContentAsString()).get("id").asLong();

        // Create task under source project
        MvcResult tRes = mockMvc.perform(post("/api/tasks")
                        .session(mgrSession)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"CI Atomic Task\",\"status\":\"TODO\",\"projectId\":" + sourceProjId + "}"))
                .andExpect(status().isCreated())
                .andReturn();
        long taskId = objectMapper.readTree(tRes.getResponse().getContentAsString()).get("id").asLong();

        long transferCountBefore = taskTransferRepository.count();

        // 1) Simulated failure MUST rollback atomically
        mockMvc.perform(post("/api/tasks/" + taskId + "/transfer")
                        .session(mgrSession)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetProjectId\":" + targetProjId + ",\"note\":\"Rollback test\",\"markInProgress\":true,\"simulateFailure\":true}"))
                .andExpect(status().is5xxServerError());

        assertEquals(sourceProjId, taskRepository.findById(taskId).orElseThrow().getProject().getId());
        assertEquals("TODO", taskRepository.findById(taskId).orElseThrow().getStatus());
        assertEquals(transferCountBefore, taskTransferRepository.count());

        // 2) Valid atomic transfer MUST commit task move + audit log row together
        mockMvc.perform(post("/api/tasks/" + taskId + "/transfer")
                        .session(mgrSession)
                        .header("X-CSRF-TOKEN", csrf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetProjectId\":" + targetProjId + ",\"note\":\"Commit test\",\"markInProgress\":true,\"simulateFailure\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.toProjectId").value(targetProjId));

        assertEquals(targetProjId, taskRepository.findById(taskId).orElseThrow().getProject().getId());
        assertEquals("IN_PROGRESS", taskRepository.findById(taskId).orElseThrow().getStatus());
        assertEquals(transferCountBefore + 1, taskTransferRepository.count());

        // Cleanup: delete task first (cascades task_transfers), then delete projects (enforces ON DELETE RESTRICT)
        mockMvc.perform(delete("/api/tasks/" + taskId)
                        .session(mgrSession)
                        .header("X-CSRF-TOKEN", csrf))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/projects/" + sourceProjId)
                        .session(mgrSession)
                        .header("X-CSRF-TOKEN", csrf))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/projects/" + targetProjId)
                        .session(mgrSession)
                        .header("X-CSRF-TOKEN", csrf))
                .andExpect(status().isNoContent());
    }

    @Test
    @Order(6)
    void securityHeadersArePresentOnResponses() throws Exception {
        mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().exists("Content-Security-Policy"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"));
    }
}

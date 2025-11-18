package com.example.taskmanager.integration;

import com.example.taskmanager.dto.CreateProjectRequest;
import com.example.taskmanager.dto.CreateTaskRequest;
import com.example.taskmanager.entity.TaskStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"AWS_REGION=eu-central-1", "COGNITO_POOL_ID=dummy"})
@AutoConfigureMockMvc
public class TaskControllerIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    @Test void listTasks_withoutJwt_shouldBe401() throws Exception {
        mvc.perform(get("/api/v1/projects/"+java.util.UUID.randomUUID()+"/tasks"))
                .andExpect(status().isUnauthorized());
    }

    @Test void createTask_withInvalidStatus_shouldReturnBadRequest() throws Exception {
        CreateProjectRequest p = new CreateProjectRequest(); p.setName("P-invalid"); p.setDescription("d");
        var projResult = mvc.perform(post("/api/v1/projects")
                .with(jwt().jwt(j -> j.claim("sub","user-1").claim("cognito:groups", java.util.List.of("user")))
                        .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(p)))
                .andExpect(status().isCreated()).andReturn();
        String projectId = mapper.readTree(projResult.getResponse().getContentAsString()).get("id").asText();

        String invalidPayload = """
            {
              "title": "Bad Task",
              "description": "Bad enum",
              "status": "INVALID"
            }
            """;
        mvc.perform(post("/api/v1/projects/" + projectId + "/tasks")
                .with(jwt().jwt(j -> j.claim("sub","user-1").claim("cognito:groups", java.util.List.of("user")))
                        .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON).content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.allowedValues").value("TODO, IN_PROGRESS, DONE"));
    }

    @Test void create_list_update_delete_RBAC_and_ownership() throws Exception {
        // Create project as user
        CreateProjectRequest p = new CreateProjectRequest(); p.setName("P1"); p.setDescription("d");
        var projResult = mvc.perform(post("/api/v1/projects")
                .with(jwt().jwt(j -> j.claim("sub","creator").claim("cognito:groups", java.util.List.of("user")))
                        .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(p)))
                .andExpect(status().isCreated()).andReturn();
        String projectId = mapper.readTree(projResult.getResponse().getContentAsString()).get("id").asText();

        // Create task as creator USER
        CreateTaskRequest t = new CreateTaskRequest(); t.setTitle("T1"); t.setDescription("desc"); t.setStatus(TaskStatus.TODO);
        var taskRes = mvc.perform(post("/api/v1/projects/" + projectId + "/tasks")
                .with(jwt().jwt(j -> j.claim("sub","creator").claim("cognito:groups", java.util.List.of("user")))
                        .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(t)))
                .andExpect(status().isCreated()).andReturn();
        String taskId = mapper.readTree(taskRes.getResponse().getContentAsString()).get("id").asText();

        // Owner USER can update
        CreateTaskRequest upd = new CreateTaskRequest(); upd.setTitle("T1-upd"); upd.setDescription("d2"); upd.setStatus(TaskStatus.IN_PROGRESS);
        mvc.perform(put("/api/v1/projects/"+projectId+"/tasks/"+taskId)
                .with(jwt().jwt(j -> j.claim("sub","creator").claim("cognito:groups", java.util.List.of("user")))
                        .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(upd)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("T1-upd"));

        // Different USER is forbidden (service throws NotFound -> 404)
        mvc.perform(put("/api/v1/projects/"+projectId+"/tasks/"+taskId)
                .with(jwt().jwt(j -> j.claim("sub","other-user").claim("cognito:groups", java.util.List.of("user")))
                        .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(upd)))
                .andExpect(status().isNotFound());

        // ADMIN can update
        mvc.perform(put("/api/v1/projects/"+projectId+"/tasks/"+taskId)
                .with(jwt().jwt(j -> j.claim("sub","admin-1").claim("cognito:groups", java.util.List.of("admin")))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(upd)))
                .andExpect(status().isOk());

        // Different USER cannot delete
        mvc.perform(delete("/api/v1/projects/"+projectId+"/tasks/"+taskId)
                .with(jwt().jwt(j -> j.claim("sub","other-user").claim("cognito:groups", java.util.List.of("user")))
                        .authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isNotFound());

        // ADMIN can delete
        mvc.perform(delete("/api/v1/projects/"+projectId+"/tasks/"+taskId)
                .with(jwt().jwt(j -> j.claim("sub","admin-1").claim("cognito:groups", java.util.List.of("admin")))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNoContent());
    }
}

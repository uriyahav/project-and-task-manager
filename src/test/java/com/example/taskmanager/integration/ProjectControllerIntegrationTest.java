package com.example.taskmanager.integration;

import com.example.taskmanager.dto.CreateProjectRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"AWS_REGION=eu-central-1", "COGNITO_POOL_ID=dummy"})
@AutoConfigureMockMvc
public class ProjectControllerIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    @Test void createProject_withJwt_shouldReturnCreated() throws Exception {
        CreateProjectRequest req = new CreateProjectRequest(); req.setName("Integration Project"); req.setDescription("desc");
        mvc.perform(post("/api/v1/projects")
                .with(jwt().jwt(jwt -> jwt.claim("sub","test-user").claim("cognito:groups", java.util.List.of("user")))
                        .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Integration Project"));
    }

    @Test void listProjects_withoutJwt_shouldBe401() throws Exception {
        mvc.perform(get("/api/v1/projects")).andExpect(status().isUnauthorized());
    }

    @Test void update_delete_requiresAdmin_userForbidden_adminAllowed() throws Exception {
        // Create project as user
        CreateProjectRequest create = new CreateProjectRequest(); create.setName("P1"); create.setDescription("d");
        var createRes = mvc.perform(post("/api/v1/projects")
                .with(jwt().jwt(j -> j.claim("sub","user-1").claim("cognito:groups", java.util.List.of("user")))
                        .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(create)))
                .andExpect(status().isCreated()).andReturn();
        String projectId = mapper.readTree(createRes.getResponse().getContentAsString()).get("id").asText();

        // Try update as USER -> 403
        CreateProjectRequest upd = new CreateProjectRequest(); upd.setName("P1-upd"); upd.setDescription("d2");
        mvc.perform(put("/api/v1/projects/"+projectId)
                .with(jwt().jwt(j -> j.claim("sub","user-1").claim("cognito:groups", java.util.List.of("user")))
        .authorities(new SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(upd)))
                .andExpect(status().isForbidden());

        // Update as ADMIN -> 200
        mvc.perform(put("/api/v1/projects/"+projectId)
                .with(jwt().jwt(j -> j.claim("sub","admin-1").claim("cognito:groups", java.util.List.of("admin")))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(upd)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("P1-upd"));

        // Delete as USER -> 403
        mvc.perform(delete("/api/v1/projects/"+projectId)
                .with(jwt().jwt(j -> j.claim("sub","user-1").claim("cognito:groups", java.util.List.of("user")))))
                .andExpect(status().isForbidden());

        // Delete as ADMIN -> 204
        mvc.perform(delete("/api/v1/projects/"+projectId)
                .with(jwt().jwt(j -> j.claim("sub","admin-1").claim("cognito:groups", java.util.List.of("admin")))
        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNoContent());
    }
}

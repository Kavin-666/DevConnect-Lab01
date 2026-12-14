package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DevConnectApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SkillRepository skillRepository;

    private Long javaSkillId;
    private Long springSkillId;

    @BeforeEach
    void setUpSkills() {
        javaSkillId = skillRepository.findByNameIgnoreCase("Java")
                .orElseGet(() -> skillRepository.save(new Skill("Java", "Backend")))
                .getSkillId();
        springSkillId = skillRepository.findByNameIgnoreCase("Spring Boot")
                .orElseGet(() -> skillRepository.save(new Skill("Spring Boot", "Framework")))
                .getSkillId();
    }

    @Test
    void endToEndDeveloperAndProjectFlow() throws Exception {
        // 1. Create two developers
        String dev1Body = """
                {
                  "name": "Alice",
                  "email": "alice@test.com",
                  "phoneNumber": "9000000001",
                  "bio": "Java backend dev",
                  "city": "Bengaluru",
                  "yearsOfExperience": 3.0,
                  "gitHubUrl": "alice-dev",
                  "linkedInUrl": "https://linkedin.com/in/alice-dev",
                  "skillIds": [%d, %d]
                }
                """.formatted(javaSkillId, springSkillId);

        MvcResult dev1Res = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dev1Body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.developerId").isNumber())
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.skills", hasSize(2)))
                .andReturn();

        long dev1Id = objectMapper.readTree(dev1Res.getResponse().getContentAsString())
                .get("developerId").asLong();

        // Duplicate email -> 409 Conflict
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dev1Body))
                .andExpect(status().isConflict());

        // Unknown developer ID -> 404 Not Found
        mockMvc.perform(get("/api/v1/developers/999999"))
                .andExpect(status().isNotFound());

        // List & Get by ID
        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.developerId == " + dev1Id + ")].name").value(hasItem("Alice")));

        mockMvc.perform(get("/api/v1/developers/" + dev1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@test.com"));

        // PATCH developer: update city only, bio/name remain unchanged
        mockMvc.perform(patch("/api/v1/developers/" + dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "city": "Chennai" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Chennai"))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.bio").value("Java backend dev"));

        // PUT developer: full replacement
        mockMvc.perform(put("/api/v1/developers/" + dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice Updated",
                                  "email": "alice@test.com",
                                  "phoneNumber": "9000000001",
                                  "bio": "Updated bio",
                                  "city": "Hyderabad",
                                  "yearsOfExperience": 4.0,
                                  "gitHubUrl": "alice-dev",
                                  "linkedInUrl": "https://linkedin.com/in/alice-dev",
                                  "skillIds": [%d]
                                }
                                """.formatted(javaSkillId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Updated"))
                .andExpect(jsonPath("$.city").value("Hyderabad"))
                .andExpect(jsonPath("$.skills", hasSize(1)));

        // Search developers by matching & nonmatching skill
        mockMvc.perform(get("/api/v1/developers/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.developerId == " + dev1Id + ")]").isNotEmpty());

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Rust"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // 2. Create project owned by dev1 and also having dev1 as member
        String projectBody = """
                {
                  "title": "DevConnect Core",
                  "description": "API platform",
                  "status": "OPEN",
                  "ownerId": %d,
                  "members": [
                    { "developerId": %d, "memberRole": "OWNER" }
                  ]
                }
                """.formatted(dev1Id, dev1Id);

        MvcResult projRes = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").isNumber())
                .andExpect(jsonPath("$.owner.developerId").value(dev1Id))
                .andExpect(jsonPath("$.members", hasSize(1)))
                .andReturn();

        JsonNode projJson = objectMapper.readTree(projRes.getResponse().getContentAsString());
        long projectId = projJson.get("projectId").asLong();

        // Duplicate project title for same owner -> 409 Conflict
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(projectBody))
                .andExpect(status().isConflict());

        // Unknown project ID -> 404 Not Found
        mockMvc.perform(get("/api/v1/projects/999999"))
                .andExpect(status().isNotFound());

        // PATCH project: update status only, title/description remain unchanged
        mockMvc.perform(patch("/api/v1/projects/" + projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "status": "IN_PROGRESS" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.title").value("DevConnect Core"))
                .andExpect(jsonPath("$.description").value("API platform"));

        // PUT project: replace members with same developer (verifies flush/orphanRemoval works)
        mockMvc.perform(put("/api/v1/projects/" + projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "DevConnect Core v2",
                                  "description": "Updated API platform",
                                  "status": "COMPLETED",
                                  "ownerId": %d,
                                  "members": [
                                    { "developerId": %d, "memberRole": "ADMIN" }
                                  ]
                                }
                                """.formatted(dev1Id, dev1Id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DevConnect Core v2"))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.members[0].memberRole").value("ADMIN"));

        // Search projects by skill (distinct, no duplicates)
        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectId").value(projectId));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Haskell"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Projects by developer ID (distinct even when owner + member)
        mockMvc.perform(get("/api/v1/projects/developer/" + dev1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectId").value(projectId));
    }
}

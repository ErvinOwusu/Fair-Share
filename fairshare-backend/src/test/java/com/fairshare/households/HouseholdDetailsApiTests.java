package com.fairshare.households;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql("/households-schema.sql")
class HouseholdDetailsApiTests {
    @Autowired
    MockMvc mvc;
    @Autowired
    HouseholdService households;
    @Autowired
    JdbcTemplate jdbc;
    @MockitoBean
    SupabaseAuthClient auth;

    @Test
    void createsHouseholdForAuthenticatedUserAndListsOnlyTheirMemberships()
            throws Exception {
        UUID user = UUID.randomUUID();
        UUID otherOwner = UUID.randomUUID();
        var shared = households.create("Shared Home", otherOwner);
        households.create("Private Home", otherOwner);
        jdbc.update(
                "insert into household_members (household_id, user_id) values"
                + " (?, ?)", shared.id(), user);
        when(auth.requireUserId("Bearer user")).thenReturn(user);

        mvc.perform(post("/api/households")
                .header("Authorization", "Bearer user")
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"  New Home  "}
                        """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("New Home"))
            .andExpect(jsonPath("$.ownerUserId").value(user.toString()))
            .andExpect(jsonPath("$.memberUserIds.length()").value(1))
            .andExpect(jsonPath("$.memberUserIds[0]").value(user.toString()));

        mvc.perform(get("/api/households")
                .header("Authorization", "Bearer user"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].name",
                containsInAnyOrder("New Home", "Shared Home")));
    }

    @Test
    void returnsBadRequestForInvalidHouseholdNamesWithoutCreatingMemberships()
            throws Exception {
        UUID user = UUID.randomUUID();
        when(auth.requireUserId("Bearer user")).thenReturn(user);

        for (String body : new String[] {"{}", "{\"name\":\"   \"}",
                "{\"name\":\"%s\"}".formatted("a".repeat(101))}) {
            mvc.perform(post("/api/households")
                    .header("Authorization", "Bearer user")
                    .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        }

        mvc.perform(get("/api/households")
                .header("Authorization", "Bearer user"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void ownerAndMemberCanReadHouseholdDetails() throws Exception {
        UUID owner = UUID.randomUUID();
        UUID member = UUID.randomUUID();
        var household = households.create("Our Home", owner);
        jdbc.update(
                "insert into household_members (household_id, user_id) values"
                + " (?, ?)", household.id(), member);
        when(auth.requireUserId("Bearer owner")).thenReturn(owner);
        when(auth.requireUserId("Bearer member")).thenReturn(member);
        for (String token : new String[] { "owner", "member" }) {
            mvc.perform(get("/api/households/{id}", household.id())
                    .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(household.id().toString()))
                .andExpect(jsonPath("$.name").value("Our Home"))
                .andExpect(jsonPath("$.ownerUserId").value(owner.toString()))
                .andExpect(jsonPath("$.memberUserIds.length()").value(2))
                .andExpect(jsonPath("$.createdAt").exists());
        }
        assertEquals(2, households.getForUser(household.id(), member)
                .memberUserIds().size());
    }

    @Test
    void missingAndNonMemberHouseholdsReturnNotFound() throws Exception {
        var household = households.create("Private Home", UUID.randomUUID());
        when(auth.requireUserId("Bearer outsider")).thenReturn(UUID
                .randomUUID());
        for (UUID id : new UUID[] { household.id(), UUID.randomUUID() }) {
            mvc.perform(get("/api/households/{id}", id)
                    .header("Authorization", "Bearer outsider"))
                .andExpect(status().isNotFound());
        }
    }

    @Test
    void requiresAuthentication() throws Exception {
        when(auth.requireUserId(null))
                .thenThrow(
                new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        mvc.perform(get("/api/households/{id}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void malformedHouseholdIdReturnsBadRequest() throws Exception {
        mvc.perform(get("/api/households/not-a-uuid")
                .header("Authorization", "Bearer member"))
            .andExpect(status().isBadRequest());
    }
}

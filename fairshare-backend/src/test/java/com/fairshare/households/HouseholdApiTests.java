package com.fairshare.households;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HouseholdApiTests {

    @Autowired
    MockMvc mvc;

    @Test
    void rejectsHouseholdCreationWithoutLogin() throws Exception {
        mvc.perform(post("/api/households")
                .contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"Our Home"}
                """)).andExpect(status().isUnauthorized());
    }
}

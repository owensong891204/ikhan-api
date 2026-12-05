package kr.ikhan.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
class ApiSmokeTest {
    @Autowired
    MockMvc mvc;

    @Test
    void publicMaterialsAreSeeded() throws Exception {
        mvc.perform(get("/v1/materials").param("locale", "en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[1].name").value("Silk"));
    }

    @Test
    void adminRequiresLogin() throws Exception {
        mvc.perform(get("/admin/fabrics")).andExpect(status().isForbidden());
    }

    @Test
    void loginThenCreateFabricAndSeeItPublicly() throws Exception {
        String body = mvc.perform(post("/admin/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@test.local\",\"password\":\"test-password\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = body.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");

        mvc.perform(post("/admin/fabrics").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"ITY-0001","materialId":1,"nameKo":"ITY 블랙","nameEn":"ITY Black",
                                 "colors":"Black, Navy","showDomestic":true,"showExport":false}
                                """))
                .andExpect(status().isCreated());

        mvc.perform(get("/v1/fabrics").param("site", "DOMESTIC").param("material", "ITY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].colors[1]").value("Navy"));
        mvc.perform(get("/v1/fabrics").param("site", "EXPORT"))
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void inquiryNeedsContact() throws Exception {
        mvc.perform(post("/v1/inquiries").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"site\":\"EXPORT\",\"type\":\"SAMPLE\",\"name\":\"Juan\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/v1/inquiries").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"site\":\"EXPORT\",\"type\":\"SAMPLE\",\"name\":\"Juan\",\"whatsapp\":\"+639170000000\"}"))
                .andExpect(status().isCreated());
    }
}

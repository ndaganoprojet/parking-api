package bd.parking.parking_api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {
        "app.admin.username=admin",
        "app.admin.password=test-password",
        "spring.datasource.url=jdbc:sqlite:target/test-parking.db"
})
@AutoConfigureMockMvc
class ParkingApiTests {

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper json;

    @BeforeEach
    void emptyTable() {
        jdbc.update("DELETE FROM vehicles");
    }

    private String login() throws Exception {
        String body = mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"test-password\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(body).get("token").asText();
    }

    private static final String CAR = "{\"plateNumber\":\"UBA 123A\",\"ownerName\":\"Integre\",\"category\":\"Car\"}";

    @Test
    void noToken_gives401() throws Exception {
        mvc.perform(get("/vehicles")).andExpect(status().isUnauthorized());
    }

    @Test
    void fakeToken_gives401() throws Exception {
        mvc.perform(get("/vehicles").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPassword_gives401() throws Exception {
        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void addVehicle_gives201() throws Exception {
        mvc.perform(post("/vehicles").header("Authorization", login())
                        .contentType(MediaType.APPLICATION_JSON).content(CAR))
                .andExpect(status().isCreated());
    }

    @Test
    void samePlateTwice_gives409() throws Exception {
        String token = login();
        mvc.perform(post("/vehicles").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(CAR));
        mvc.perform(post("/vehicles").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(CAR))
                .andExpect(status().isConflict());
    }

    @Test
    void missingPlate_gives400() throws Exception {
        mvc.perform(post("/vehicles").header("Authorization", login())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\":\"Integre\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteUnknownPlate_gives404() throws Exception {
        mvc.perform(delete("/vehicles/NOPE").header("Authorization", login()))
                .andExpect(status().isNotFound());
    }
        @Test
    void getUnknownPlate_gives404() throws Exception {
        mvc.perform(get("/vehicles/{plate}", "NOPE").header("Authorization", login()))
                .andExpect(status().isNotFound());
    }
        @Test
    void getExistingPlate_gives200() throws Exception {
        String token = login();
        mvc.perform(post("/vehicles").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(CAR));
        mvc.perform(get("/vehicles/{plate}", "NOPE").header("Authorization", token))
                .andExpect(status().isNotFound());
    }
}

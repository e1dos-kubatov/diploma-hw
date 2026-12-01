package kg.hotelwork;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Verifies the hardest requirement: data of one hotel is never visible to another. */
@SpringBootTest
@AutoConfigureMockMvc
class TenantIsolationTest {
    @Autowired MockMvc mvc;

    private String register(String hotel, String email) throws Exception {
        String body = """
            {"hotelName":"%s","fullName":"Owner","email":"%s","password":"password123"}""".formatted(hotel, email);
        String res = mvc.perform(post("/api/auth/register-hotel").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(res, "$.token");
    }

    @Test
    void otherHotelCannotSeeOrChangeTasks() throws Exception {
        String a = register("Hotel A", "a@test.kg");
        String b = register("Hotel B", "b@test.kg");

        String created = mvc.perform(post("/api/tasks").header("Authorization", "Bearer " + a)
                .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Fix AC\",\"type\":\"MAINTENANCE\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(created, "$.id");

        mvc.perform(get("/api/tasks").header("Authorization", "Bearer " + b))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(patch("/api/tasks/" + id + "/status").header("Authorization", "Bearer " + b)
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DONE\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void requestsWithoutTokenAreRejected() throws Exception {
        mvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized());
    }
}

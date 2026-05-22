package tdsa.kr4.user;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Задания 10.2 / 11.1: кастомная валидация
 */
@SpringBootTest
@AutoConfigureMockMvc
class UserValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void rejectsPayloadThatViolatesEveryConstraint() throws Exception {
        String body = """
                {
                  "username": "",
                  "age": 15,
                  "email": "not-an-email",
                  "password": "short"
                }
                """;

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.details", hasItem(containsString("username"))))
                .andExpect(jsonPath("$.details", hasItem(containsString("age must be greater than 18"))))
                .andExpect(jsonPath("$.details", hasItem(containsString("email"))))
                .andExpect(jsonPath("$.details", hasItem(containsString("password length"))));
    }

    @Test
    void rejectsAgeEqualToEighteenBecauseConstraintIsStrictlyGreater() throws Exception {
        String body = """
                {
                  "username": "boundary_user",
                  "age": 18,
                  "email": "boundary@example.com",
                  "password": "password123"
                }
                """;

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.details", hasItem(containsString("age must be greater than 18"))));
    }

    @Test
    void rejectsPasswordLongerThanSixteenCharacters() throws Exception {
        String body = """
                {
                  "username": "long_password_user",
                  "age": 30,
                  "email": "longpass@example.com",
                  "password": "thisPasswordIsWayTooLong"
                }
                """;

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.details", hasItem(containsString("password length"))));
    }
}

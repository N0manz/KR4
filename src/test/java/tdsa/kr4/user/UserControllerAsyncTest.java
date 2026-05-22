package tdsa.kr4.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Задания 11.1 / 11.2: тесты для 3 эндпойнтов юзера
 * Тесты ассинхронные
 */
@SpringBootTest
@AutoConfigureMockMvc
class UserControllerAsyncTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserStore store;

    private final Faker faker = new Faker();

    @BeforeEach
    void isolateState() {
        store.clear();
    }

    private UserRequest randomUser() {
        return new UserRequest(
                faker.internet().username(),
                faker.number().numberBetween(19, 90),
                faker.internet().emailAddress(),
                faker.internet().password(8, 16),
                faker.phoneNumber().cellPhone());
    }

    private long registerUser(UserRequest request) throws Exception {
        MvcResult started = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(request().asyncStarted())
                .andReturn();

        String json = mockMvc.perform(asyncDispatch(started))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(json).get("id").asLong();
    }

    @Nested
    @DisplayName("POST /users")
    class CreateUser {

        @Test
        void createsUserAndReturns201WithExpectedStructure() throws Exception {
            UserRequest request = randomUser();

            MvcResult started = mockMvc.perform(post("/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(request().asyncStarted())
                    .andReturn();

            mockMvc.perform(asyncDispatch(started))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.username").value(request.username()))
                    .andExpect(jsonPath("$.age").value(request.age()))
                    .andExpect(jsonPath("$.email").value(request.email()))
                    .andExpect(jsonPath("$.phone").value(request.phone()))
                    .andExpect(jsonPath("$.password").doesNotExist());
        }

        @Test
        void appliesDefaultPhoneWhenPhoneIsOmitted() throws Exception {
            UserRequest request = new UserRequest(
                    faker.internet().username(),
                    faker.number().numberBetween(19, 90),
                    faker.internet().emailAddress(),
                    faker.internet().password(8, 16),
                    null);

            MvcResult started = mockMvc.perform(post("/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(request().asyncStarted())
                    .andReturn();

            mockMvc.perform(asyncDispatch(started))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.phone").value("Unknown"));
        }
    }

    @Nested
    @DisplayName("GET /users/{id}")
    class GetUser {

        @Test
        void returns200ForExistingUser() throws Exception {
            UserRequest request = randomUser();
            long id = registerUser(request);

            mockMvc.perform(get("/users/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.username").value(request.username()));
        }

        @Test
        void returns404ForMissingUser() throws Exception {
            mockMvc.perform(get("/users/{id}", 99999))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.error").value("Not Found"));
        }
    }

    @Nested
    @DisplayName("DELETE /users/{id}")
    class DeleteUser {

        @Test
        void returns204ForExistingUser() throws Exception {
            long id = registerUser(randomUser());

            mockMvc.perform(delete("/users/{id}", id))
                    .andExpect(status().isNoContent());
        }

        @Test
        void returns404WhenDeletingTheSameUserTwice() throws Exception {
            long id = registerUser(randomUser());

            mockMvc.perform(delete("/users/{id}", id))
                    .andExpect(status().isNoContent());

            mockMvc.perform(delete("/users/{id}", id))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404));
        }
    }
}

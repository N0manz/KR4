package tdsa.kr4.exception;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Задание 10.1: кастомные эксепшены
 */
@SpringBootTest
@AutoConfigureMockMvc
class DemoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void customExceptionAReturnsConflictWithErrorBody() throws Exception {
        mockMvc.perform(get("/demo/exception-a")
                        .param("balance", "10")
                        .param("amount", "100"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value(containsString("Insufficient funds")))
                .andExpect(jsonPath("$.path").value("/demo/exception-a"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void exceptionAEndpointSucceedsWhenConditionIsMet() throws Exception {
        mockMvc.perform(get("/demo/exception-a")
                        .param("balance", "500")
                        .param("amount", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.balanceAfter").value(400));
    }

    @Test
    void customExceptionBReturnsNotFoundWithErrorBody() throws Exception {
        mockMvc.perform(get("/demo/exception-b/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(containsString("not found")))
                .andExpect(jsonPath("$.path").value("/demo/exception-b/999"));
    }

    @Test
    void exceptionBEndpointSucceedsForExistingResource() throws Exception {
        mockMvc.perform(get("/demo/exception-b/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Demo resource"));
    }
}

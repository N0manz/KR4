package tdsa.kr4.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Задание 11.2: тест на ассинхронную обработку регистрации
 */
@SpringBootTest
class UserServiceAsyncTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserStore store;

    @BeforeEach
    void isolateState() {
        store.clear();
    }

    @Test
    void registerAsyncCompletesOnAnotherThreadAndStoresUser() {
        UserRequest request = new UserRequest(
                "async_user", 27, "async@example.com", "password1", "+1-555-0100");

        CompletableFuture<User> future = userService.registerAsync(request);

        await().atMost(Duration.ofSeconds(3)).until(future::isDone);

        User user = future.join();
        assertThat(user.getId()).isNotNull();
        assertThat(user.getUsername()).isEqualTo("async_user");
        assertThat(user.getPhone()).isEqualTo("+1-555-0100");
        assertThat(store.findById(user.getId())).isPresent();
    }

    @Test
    void multipleConcurrentRegistrationsAllComplete() {
        CompletableFuture<User> first = userService.registerAsync(
                new UserRequest("user_one", 21, "one@example.com", "password1", null));
        CompletableFuture<User> second = userService.registerAsync(
                new UserRequest("user_two", 22, "two@example.com", "password2", null));

        await().atMost(Duration.ofSeconds(3))
                .until(() -> first.isDone() && second.isDone());

        assertThat(first.join().getId()).isNotNull();
        assertThat(second.join().getId()).isNotNull();
        assertThat(first.join().getId()).isNotEqualTo(second.join().getId());
    }
}

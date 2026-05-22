package tdsa.kr4.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tdsa.kr4.exception.CustomExceptionB;

/**
 * Задание 11.1
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserStore store;

    @InjectMocks
    private UserService service;

    @Test
    void getByIdReturnsUserWhenPresent() {
        User stored = new User();
        stored.setId(7L);
        stored.setUsername("alice");
        when(store.findById(7L)).thenReturn(Optional.of(stored));

        User result = service.getById(7L);

        assertThat(result.getUsername()).isEqualTo("alice");
        verify(store).findById(7L);
    }

    @Test
    void getByIdThrowsCustomExceptionBWhenAbsent() {
        when(store.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(404L))
                .isInstanceOf(CustomExceptionB.class)
                .hasMessageContaining("404");
    }

    @Test
    void deleteByIdSucceedsWhenUserExists() {
        when(store.deleteById(3L)).thenReturn(true);

        service.deleteById(3L);

        verify(store).deleteById(3L);
    }

    @Test
    void deleteByIdThrowsCustomExceptionBWhenUserMissing() {
        when(store.deleteById(anyLong())).thenReturn(false);

        assertThatThrownBy(() -> service.deleteById(123L))
                .isInstanceOf(CustomExceptionB.class)
                .hasMessageContaining("123");
    }

    @Test
    void registerAsyncSavesUserAndDefaultsMissingPhone() {
        when(store.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserRequest request = new UserRequest("bob", 25, "bob@example.com", "password1", null);
        User saved = service.registerAsync(request).join();

        assertThat(saved.getId()).isEqualTo(1L);
        assertThat(saved.getUsername()).isEqualTo("bob");
        assertThat(saved.getPhone()).isEqualTo("Unknown");
        verify(store).save(any(User.class));
    }
}

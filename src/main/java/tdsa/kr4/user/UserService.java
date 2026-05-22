package tdsa.kr4.user;

import java.util.concurrent.CompletableFuture;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import tdsa.kr4.exception.CustomExceptionB;

@Service
public class UserService {

    private final UserStore store;

    public UserService(UserStore store) {
        this.store = store;
    }


    @Async
    public CompletableFuture<User> registerAsync(UserRequest request) {
        User user = new User();
        user.setUsername(request.username());
        user.setAge(request.age());
        user.setEmail(request.email());
        user.setPassword(request.password());
        user.setPhone(request.phoneOrDefault());
        return CompletableFuture.completedFuture(store.save(user));
    }

    public User getById(long id) {
        return store.findById(id)
                .orElseThrow(() -> new CustomExceptionB("User with id=" + id + " not found"));
    }

    public void deleteById(long id) {
        if (!store.deleteById(id)) {
            throw new CustomExceptionB("User with id=" + id + " not found");
        }
    }
}

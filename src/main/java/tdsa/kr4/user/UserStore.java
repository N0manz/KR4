package tdsa.kr4.user;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;

@Component
public class UserStore {

    private final ConcurrentHashMap<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public User save(User user) {
        long id = sequence.incrementAndGet();
        user.setId(id);
        users.put(id, user);
        return user;
    }

    public Optional<User> findById(long id) {
        return Optional.ofNullable(users.get(id));
    }

    public boolean deleteById(long id) {
        return users.remove(id) != null;
    }

    public void clear() {
        users.clear();
        sequence.set(0);
    }
}

package tdsa.kr4.user;


public record UserResponse(
        Long id,
        String username,
        int age,
        String email,
        String phone
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getAge(),
                user.getEmail(),
                user.getPhone());
    }
}

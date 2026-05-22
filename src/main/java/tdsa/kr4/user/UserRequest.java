package tdsa.kr4.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record UserRequest(

        @NotBlank(message = "username must not be blank")
        String username,

        @NotNull(message = "age is required")
        @Min(value = 19, message = "age must be greater than 18")
        Integer age,

        @NotBlank(message = "email must not be blank")
        @Email(message = "email must be a valid email address")
        String email,

        @NotBlank(message = "password must not be blank")
        @Size(min = 8, max = 16, message = "password length must be between 8 and 16 characters")
        String password,

        String phone
) {

    public String phoneOrDefault() {
        return (phone == null || phone.isBlank()) ? "Unknown" : phone;
    }
}

package tdsa.kr4.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record ProductRequest(

        @NotBlank(message = "title must not be blank")
        String title,

        @NotNull(message = "price is required")
        @Positive(message = "price must be positive")
        BigDecimal price,

        @NotNull(message = "count is required")
        @PositiveOrZero(message = "count must not be negative")
        Integer count,

        @NotBlank(message = "description must not be blank")
        String description
) {
}

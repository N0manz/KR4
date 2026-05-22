package tdsa.kr4.product;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Задание 9.1: проверка миграций
 */
@SpringBootTest
class ProductMigrationTest {

    @Autowired
    private ProductRepository repository;

    @Test
    void initialMigrationCreatesProductTableWithTwoSeededRows() {
        List<Product> products = repository.findAll();

        assertThat(products).hasSize(2);
        assertThat(products)
                .extracting(Product::getTitle)
                .containsExactlyInAnyOrder("Mechanical Keyboard", "Wireless Mouse");
        assertThat(products)
                .allSatisfy(p -> {
                    assertThat(p.getPrice()).isNotNull();
                    assertThat(p.getCount()).isNotNull();
                });
    }

    @Test
    void secondMigrationAddsNotNullDescriptionColumn() {
        List<Product> products = repository.findAll();

        assertThat(products)
                .isNotEmpty()
                .allSatisfy(p -> assertThat(p.getDescription()).isNotNull().isNotBlank());
    }
}

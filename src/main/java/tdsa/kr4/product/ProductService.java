package tdsa.kr4.product;

import java.util.List;
import org.springframework.stereotype.Service;
import tdsa.kr4.exception.CustomExceptionB;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CustomExceptionB("Product with id=" + id + " not found"));
    }

    public Product create(ProductRequest request) {
        Product product = new Product();
        product.setTitle(request.title());
        product.setPrice(request.price());
        product.setCount(request.count());
        product.setDescription(request.description());
        return repository.save(product);
    }
}

package dev.stockmanagement.stock;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends MongoRepository<Product, String> {
    Optional<Product> findBySerialNumber(String serialNumber);
    Optional<List<Product>> findByNameContainingIgnoreCase(String name);
    Optional<List<Product>> findByNameContainingIgnoreCaseOrNicknameContainingIgnoreCase(String name, String nickname);
    Optional<List<Product>> findByNameContainingIgnoreCaseAndNicknameContainingIgnoreCase(String name, String nickname);
}

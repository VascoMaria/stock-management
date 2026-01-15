package dev.stockmanagement.stock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public Product createProduct(Product product) throws Exception {

        return productRepository.save(product);
    }

    // Função para deletar um produto pelo ID
    public void deleteProductById(String id) throws Exception {
        Optional<Product> existingProduct = productRepository.findById(id);
        if (!existingProduct.isPresent()) {
            throw new Exception("Product with id " + id + " does not exist.");
        }
        productRepository.deleteById(id);
    }

    // Função para salvar alterações em um produto existente
    public Product updateProduct(Product product) throws Exception {
        Optional<Product> existingProduct = productRepository.findById(product.getId());
        if (!existingProduct.isPresent()) {
            throw new Exception("Product with id " + product.getId() + " does not exist.");
        }
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(String id) {
        return productRepository.findById(id);
    }

    public Optional<Product> getProductBySerialNumber(String serialNumber) {
        return productRepository.findBySerialNumber(serialNumber);
    }

    public Optional<List<Product>> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    public Optional<List<Product>> searchProductsByNameOrNickname(String nameOrNickname) {
        return productRepository.findByNameContainingIgnoreCaseOrNicknameContainingIgnoreCase(nameOrNickname, nameOrNickname);
    }
    public Optional<List<Product>> searchProductsByCombinedNameAndNickname(String[] terms) {
        return productRepository.findByNameContainingIgnoreCaseAndNicknameContainingIgnoreCase(terms[0], terms[1]);
    }


    // Função para aumentar a quantidade de estoque e registrar no histórico
    public Product increaseStock(String id, int amount) throws Exception {
        Optional<Product> existingProduct = productRepository.findById(id);
        if (!existingProduct.isPresent()) {
            throw new Exception("Product with id " + id + " does not exist.");
        }
        Product product = existingProduct.get();
        product.setQuantity(product.getQuantity() + amount);
        HistoryRecord record = new HistoryRecord("add", amount, new Date(),null);
        product.getHistory().add(record);
        return productRepository.save(product);
    }

    // Função para diminuir a quantidade de estoque e registrar no histórico
    public Product decreaseStock(String id, int amount, String buyer) throws Exception {
        Optional<Product> existingProduct = productRepository.findById(id);
        if (!existingProduct.isPresent()) {
            throw new Exception("Product with id " + id + " does not exist.");
        }
        Product product = existingProduct.get();
        if (product.getQuantity() < amount) {
            throw new Exception("Not enough stock to remove " + amount + " units.");
        }
        product.setQuantity(product.getQuantity() - amount);
        HistoryRecord record = new HistoryRecord("remove", amount, new Date(),buyer);
        product.getHistory().add(record);
        return productRepository.save(product);
    }

    public Product increaseMinimumQuantity(String id, int amount) throws Exception {
        Optional<Product> existingProduct = productRepository.findById(id);
        if (!existingProduct.isPresent()) {
            throw new Exception("Product with id " + id + " does not exist.");
        }
        Product product = existingProduct.get();
        product.setMinimumQuantity(product.getMinimumQuantity() + amount);
        return productRepository.save(product);
    }

    // Método para diminuir o minimumQuantity
    public Product decreaseMinimumQuantity(String id, int amount) throws Exception {
        Optional<Product> existingProduct = productRepository.findById(id);
        if (!existingProduct.isPresent()) {
            throw new Exception("Product with id " + id + " does not exist.");
        }
        Product product = existingProduct.get();
        if (product.getMinimumQuantity() - amount < 0) {
            throw new Exception("The minimum quantity cannot be negative.");
        }
        product.setMinimumQuantity(product.getMinimumQuantity() - amount);
        return productRepository.save(product);
    }
}

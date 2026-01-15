package dev.stockmanagement.stock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private EmailService emailService;


    private static final String UPLOAD_DIR = "uploads/";
    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @PostMapping
    public ResponseEntity<?> addProduct(@RequestBody Product product) {
        try {
            logger.info("Adicionando produto: {}", product.getName());
            HistoryRecord historyRecord = new HistoryRecord();
            historyRecord.setType("add");
            historyRecord.setQuantity(product.getQuantity());
            historyRecord.setDate(new Date());
            product.setHistory(List.of(historyRecord));

            Product savedProduct = productService.createProduct(product);
            logger.info("Produto salvo com sucesso: {}", savedProduct.getId());
            return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
        } catch (Exception e) {
            logger.error("Erro ao adicionar produto", e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProductById(@PathVariable String id) {
        try {
            Optional<Product> productOpt = productService.getProductById(id);
            if (!productOpt.isPresent()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            Product product = productOpt.get();
            List<String> photoUrls = product.getPhotoUrls();

            // Excluir as fotos do diretório de uploads
            if (photoUrls != null && !photoUrls.isEmpty()) {
                for (String photoUrl : photoUrls) {
                    Path photoPath = Paths.get(UPLOAD_DIR, photoUrl);
                    try {
                        Files.deleteIfExists(photoPath);
                    } catch (IOException e) {
                        logger.error("Erro ao excluir a foto: " + photoUrl, e);
                        // Caso ocorra um erro ao deletar a foto, você pode decidir o que fazer:
                        // - Continuar e deletar o produto
                        // - Interromper o processo de exclusão e retornar um erro
                    }
                }
            }

            // Deletar o produto do banco de dados
            productService.deleteProductById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/{id}/photos")
    public ResponseEntity<String> uploadProductPhoto(@PathVariable String id, @RequestParam("file") MultipartFile file) throws Exception {
        Optional<Product> productOpt = productService.getProductById(id);
        if (!productOpt.isPresent()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        Product product = productOpt.get();

        File uploadDir = new File("uploads");
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String filename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(uploadDir.getAbsolutePath(), filename);

        try {
            Files.write(filePath, file.getBytes());
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        if (product.getPhotoUrls() == null) {
            product.setPhotoUrls(new ArrayList<>());
        }
        // Armazenar o caminho relativo no banco de dados
        product.getPhotoUrls().add(filename);

        // Salva o produto atualizado no MongoDB
        try {
            productService.updateProduct(product);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(filename, HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchProducts(@RequestParam(required = false) String serialNumber,
                                            @RequestParam(required = false) String name) {
        if (serialNumber != null) {
            Optional<Product> product = productService.getProductBySerialNumber(serialNumber);
            return product.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } else if (name != null) {
            // Dividir a string em termos separados
            String[] terms = name.split("\\s+");

            Optional<List<Product>> products;
            if (terms.length > 1) {
                // Caso de pesquisa combinada (nome + apelido)
                products = productService.searchProductsByCombinedNameAndNickname(terms);
            } else {
                // Pesquisa normal por nome ou apelido
                products = productService.searchProductsByNameOrNickname(name);
            }

            return products.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        }
        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }



    @GetMapping("/{id}/history")
    public ResponseEntity<String> getProductHistory(@PathVariable String id) {
        try {
            Optional<Product> productOpt = productService.getProductById(id);
            if (!productOpt.isPresent()) {
                return new ResponseEntity<>("Produto não encontrado.", HttpStatus.NOT_FOUND);
            }
            Product product = productOpt.get();
            String historyString = product.toStringHistory();
            return new ResponseEntity<>(historyString, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Erro ao obter histórico do produto", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable String id) {
        Optional<Product> product = productService.getProductById(id);
        if (!product.isPresent()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(product.get(), HttpStatus.OK);
    }

    // Endpoint para aumentar o stock
    @PostMapping("/{id}/increase")
    public ResponseEntity<Product> increaseStock(@PathVariable String id, @RequestParam int amount) {
        try {
            Product updatedProduct = productService.increaseStock(id, amount);
            return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    // Endpoint para diminuir o stock
    @PostMapping("/{id}/decrease")
    public ResponseEntity<Product> decreaseStock(@PathVariable String id, @RequestParam int amount, @RequestParam (required = false) String buyer) {
        try {
            Product updatedProduct;
            if(buyer.equals(null) || buyer.equals("") || buyer.equals(" ")){
                updatedProduct = productService.decreaseStock(id, amount, null);

            }
            else {
                updatedProduct = productService.decreaseStock(id, amount, buyer);
            }
            return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    // Endpoint para aumentar o minimumQuantity
    @PostMapping("/{id}/increase-minimum")
    public ResponseEntity<Product> increaseMinimumQuantity(@PathVariable String id, @RequestParam int amount) {
        try {
            Product updatedProduct = productService.increaseMinimumQuantity(id, amount);
            return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    // Endpoint para diminuir o minimumQuantity
    @PostMapping("/{id}/decrease-minimum")
    public ResponseEntity<Product> decreaseMinimumQuantity(@PathVariable String id, @RequestParam int amount) {
        try {
            Product updatedProduct = productService.decreaseMinimumQuantity(id, amount);
            return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
    @PostMapping("/{id}/send-email")
    public ResponseEntity<String> sendProductDetailsEmail(@PathVariable String id, @RequestParam String contactNote,
                                                          @RequestParam float quantityToDispatch ) {
        try {
            Optional<Product> productOpt = productService.getProductById(id);
            if (!productOpt.isPresent()) {
                return new ResponseEntity<>("Produto não encontrado.", HttpStatus.NOT_FOUND);
            }

            Product product = productOpt.get();

            // Verificar se a quantidade a despachar é válida
            if (quantityToDispatch > product.getQuantity()) {
                return new ResponseEntity<>("Quantidade a despachar maior que a quantidade disponível.", HttpStatus.BAD_REQUEST);
            }

            // Obter o valor por unidade diretamente do produto
            float valuePerUnit = product.getValuePerUnit();

            // Calcular o valor total
            float totalValue = product.getQuantity() * valuePerUnit;

            // Calcular o valor total
            float dispatchValue = quantityToDispatch * valuePerUnit;

            // Compor o corpo do email
            StringBuilder emailBody = new StringBuilder();
            emailBody.append("Detalhes do Produto:\n")
                    .append("Nome: ").append(product.getName()).append("\n")
                    .append("Número de Série: ").append(product.getSerialNumber()).append("\n")
                    .append("Empresa: ").append(product.getCompany()).append("\n")
                    .append("Quantidade total em stock: ").append(product.getFormattedQuantity()).append("\n")
                    .append("Valor Total em stock: ").append(totalValue).append(" ").append("euros\n\n")
                    .append("Quantidade a Despachar/Vender: ").append(quantityToDispatch).append(" ").append(product.getUnitOfMeasure()).append("\n") // Adicionando a quantidade a despachar
                    .append("Valor Total para Despacho: ").append(dispatchValue).append(" ").append("euros\n\n")
                    .append("Nota de Contato: ").append(contactNote);

            // Preparar os anexos (fotos)
            List<File> attachments = new ArrayList<>();
            if (product.getPhotoUrls() != null) {
                for (String photoUrl : product.getPhotoUrls()) {
                    File photoFile = new File(UPLOAD_DIR + photoUrl);
                    if (photoFile.exists()) {
                        attachments.add(photoFile);
                    }
                }
            }

            // Enviar o email com anexos
            emailService.sendProductDetailsEmail(
                    "example@example.com", // Email de destino
                    "Detalhes do Produto: " + product.getName(), // Assunto
                    emailBody.toString(), // Corpo do email
                    attachments // Anexos
            );

            return new ResponseEntity<>("Email enviado com sucesso.", HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Erro ao enviar o email", e);
            return new ResponseEntity<>("Erro ao enviar o email.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }




}

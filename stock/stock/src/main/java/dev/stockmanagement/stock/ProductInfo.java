package dev.stockmanagement.stock;

public class ProductInfo {
    private String productId;         // ID do produto
    private float quantity;
    private float value;
    private String unitOfMeasure;
    private String filename;          // Nome do arquivo da foto do produto (pode ser null)
    private String name;              // Nome do produto

    // Construtor
    public ProductInfo(String productId, float quantity, float value, String unitOfMeasure, String filename, String name) {
        this.productId = productId;
        this.quantity = quantity;
        this.value = value;
        this.unitOfMeasure = unitOfMeasure;
        this.filename = filename;
        this.name = name;
    }

    // Getters e Setters
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public float getQuantity() {
        return quantity;
    }

    public void setQuantity(float quantity) {
        this.quantity = quantity;
    }

    public float getValue() {
        return value;
    }

    public void setValue(float value) {
        this.value = value;
    }

    public String getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public void setUnitOfMeasure(String unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

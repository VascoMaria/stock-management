package dev.stockmanagement.stock;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "products")
public class Product {
    @Id
    private String id;
    private String name;
    private String serialNumber;
    private int quantity;
    private List<String> photoUrls; // Lista de URLs de fotos
    private String company;
    private int minimumQuantity;
    private List<HistoryRecord> history; // Histórico de operações
    private float valuePerUnit;
    private String unitOfMeasure; // Unidade de medida
    private String nickname; // Alcunha do produto

    // Getters e Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public float getValuePerUnit() {
        return valuePerUnit;
    }

    public void setValuePerUnit(float value) {
        this.valuePerUnit = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public List<String> getPhotoUrls() {
        return photoUrls;
    }

    public void setPhotoUrls(List<String> photoUrls) {
        this.photoUrls = photoUrls;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public int getMinimumQuantity() {
        return minimumQuantity;
    }

    public void setMinimumQuantity(int minimumQuantity) {
        this.minimumQuantity = minimumQuantity;
    }

    public List<HistoryRecord> getHistory() {
        return history;
    }

    public void setHistory(List<HistoryRecord> history) {
        this.history = history;
    }

    public String getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public void setUnitOfMeasure(String unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    // Métodos Adicionais
    public String getFormattedQuantity() {
        return quantity + " " + unitOfMeasure;
    }

    public String getFormattedValuePerUnit() {
        return valuePerUnit + " por " + unitOfMeasure;
    }

    public String toStringHistory() {
        if (history == null || history.isEmpty()) {
            return "Nenhum histórico disponível.";
        }

        StringBuilder historyString = new StringBuilder();
        for (HistoryRecord record : history) {
            historyString.append(record.toString()).append("\n");
        }
        return historyString.toString();
    }

    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", nickname='" + nickname + '\'' +
                ", serialNumber='" + serialNumber + '\'' +
                ", quantity=" + quantity +
                ", unitOfMeasure='" + unitOfMeasure + '\'' +
                ", company='" + company + '\'' +
                ", minimumQuantity=" + minimumQuantity +
                ", valuePerUnit=" + valuePerUnit +
                ", photoUrls=" + photoUrls +
                ", history=" + toStringHistory() +
                '}';
    }
}

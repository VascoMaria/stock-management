package dev.stockmanagement.stock;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Document(collection = "clients")
public class Client {
    @Id
    private String id;
    private String name;
    private float budget;
    private float expenses;
    private float earnings;
    private float goal;
    private String email;
    private String nif; // Opcional
    private String numberPhone; // Opcional
    private boolean hasNif ;
    private List<String> productIds; // Lista de IDs de produtos relacionados
    private Map<String, Float> clientsSoldTo; // Mapa para armazenar a contagem de vendas para cada cliente
    private List<ProductInfo> productsVender = new ArrayList<>();
    // Getters e Setters

    public boolean gethasNif() {
        return hasNif;
    }

    public void sethasNif(boolean n) {
        this.hasNif = n;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getBudget() {
        return budget;
    }

    public void setBudget(float budget) {
        this.budget = budget;
    }

    public float getExpenses() {
        return expenses;
    }

    public void setExpenses(float expenses) {
        this.expenses = expenses;
    }

    public float getEarnings() {
        return earnings;
    }

    public void setEarnings(float earnings) {
        this.earnings = earnings;
    }

    public float getGoal() {
        return goal;
    }

    public void setGoal(float goal) {
        this.goal = goal;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNif() {
        return nif;
    }

    public void setNif(String nif) {
        this.nif = nif;
    }

    public String getNumberPhone() {
        return numberPhone;
    }

    public void setNumberPhone(String numberPhone) {
        this.numberPhone = numberPhone;
    }

    public List<String> getProductIds() {
        return productIds;
    }

    public void setProductIds(List<String> productIds) {
        this.productIds = productIds;
    }


    public List<ProductInfo> getProductsVender() {
        return productsVender;
    }

    public void setProductsVender(List<ProductInfo> productsVender) {
        this.productsVender = productsVender;
    }

    public Map<String, Float> getClientsSoldTo() {
        return clientsSoldTo;
    }

    public void setClientsSoldTo(Map<String, Float> clientsSoldTo) {
        this.clientsSoldTo = clientsSoldTo;
    }

    // Método para validar se pelo menos um dos campos 'nif' ou 'numberPhone' foi fornecido
    public boolean hasValidContactInfo() {
        return (nif != null && !nif.isEmpty()) || (numberPhone != null && !numberPhone.isEmpty());
    }

}

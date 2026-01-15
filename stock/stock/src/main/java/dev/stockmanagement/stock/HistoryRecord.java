package dev.stockmanagement.stock;

import java.util.Date;
import java.text.SimpleDateFormat;

public class HistoryRecord {
    private String type; // "add" or "remove"
    private int quantity;
    private Date date;
    private String vendedor; // Atributo opcional

    public HistoryRecord() {}

    public HistoryRecord(String type, int quantity, Date date, String vendedor) {
        this.type = type;
        this.quantity = quantity;
        this.date = date;
        this.vendedor = vendedor;
    }

    // Getters and Setters

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getVendedor() {
        return vendedor;
    }

    public void setVendedor(String vendedor) {
        this.vendedor = vendedor;
    }

    @Override
    public String toString() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String formattedDate = dateFormat.format(date);
        String action = type.equals("add") ? "adicionado" : "removido";

        // Inclui o vendedor no texto caso seja uma remoção e o vendedor não seja nulo
        String vendedorInfo = (type.equals("remove") && vendedor != null) ? " para " + vendedor : "";

        return String.format("Foi %s %d unidades na data %s%s", action, quantity, formattedDate, vendedorInfo);
    }
}

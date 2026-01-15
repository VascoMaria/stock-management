package dev.stockmanagement.stock;

public class ClientSaleInfo {
    private String clientName;
    private Float salesCount;

    public ClientSaleInfo(String clientName, Float salesCount) {
        this.clientName = clientName;
        this.salesCount = salesCount;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public Float getSalesCount() {
        return salesCount;
    }

    public void setSalesCount(Float salesCount) {
        this.salesCount = salesCount;
    }

    @Override
    public String toString() {
        return "ClientSaleInfo{" +
                "clientName='" + clientName + '\'' +
                ", salesCount=" + salesCount +
                '}';
    }
}

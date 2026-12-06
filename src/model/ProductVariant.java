package model;

public class ProductVariant {
    private int idVariant;
    private int idProduct;
    private String ukuran; // "SMALL", "REGULAR", "LARGE"
    private double harga;
    private boolean isAvailable;

    public ProductVariant() {
    }

    public ProductVariant(int idVariant, int idProduct, String ukuran, double harga, boolean isAvailable) {
        this.idVariant = idVariant;
        this.idProduct = idProduct;
        this.ukuran = ukuran;
        this.harga = harga;
        this.isAvailable = isAvailable;
    }

    public int getIdVariant() {
        return idVariant;
    }

    public void setIdVariant(int idVariant) {
        this.idVariant = idVariant;
    }

    public int getIdProduct() {
        return idProduct;
    }

    public void setIdProduct(int idProduct) {
        this.idProduct = idProduct;
    }

    public String getUkuran() {
        return ukuran;
    }

    public void setUkuran(String ukuran) {
        this.ukuran = ukuran;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    @Override
    public String toString() {
        return ukuran + " - Rp " + (int) harga;
    }
}
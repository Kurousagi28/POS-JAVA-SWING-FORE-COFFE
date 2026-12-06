package model;

public class Category {
    private int idCategory;
    private String namaKategori;
    private int urutan;
    private boolean isActive;

    public Category() {
    }

    public Category(int idCategory, String namaKategori, int urutan, boolean isActive) {
        this.idCategory = idCategory;
        this.namaKategori = namaKategori;
        this.urutan = urutan;
        this.isActive = isActive;
    }

    public int getIdCategory() {
        return idCategory;
    }

    public void setIdCategory(int idCategory) {
        this.idCategory = idCategory;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public int getUrutan() {
        return urutan;
    }

    public void setUrutan(int urutan) {
        this.urutan = urutan;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    @Override
    public String toString() {
        return namaKategori;
    }
}
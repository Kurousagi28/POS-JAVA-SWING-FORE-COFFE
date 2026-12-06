package model;

import java.sql.Timestamp;

public class Order {
    private int idOrder;
    private String kodeOrder;
    private String namaPelanggan;
    private String tipePesanan; // "DINE_IN" atau "TAKE_AWAY"
    private Integer idKasir; // Nullable jika pesanan awal dari Kiosk
    private String namaKasir; // Helper dari JOIN
    private double totalHarga;
    private double uangBayar;
    private double uangKembalian;
    private String metodeBayar; // "CASH", "QRIS", "DEBIT"
    private String statusPesanan; // "MENUNGGU_BAYAR", "DIPROSES", "SELESAI", "DIBATALKAN"
    private Timestamp createdAt;

    public Order() {
    }

    public int getIdOrder() {
        return idOrder;
    }

    public void setIdOrder(int idOrder) {
        this.idOrder = idOrder;
    }

    public String getKodeOrder() {
        return kodeOrder;
    }

    public void setKodeOrder(String kodeOrder) {
        this.kodeOrder = kodeOrder;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) {
        this.namaPelanggan = namaPelanggan;
    }

    public String getTipePesanan() {
        return tipePesanan;
    }

    public void setTipePesanan(String tipePesanan) {
        this.tipePesanan = tipePesanan;
    }

    public Integer getIdKasir() {
        return idKasir;
    }

    public void setIdKasir(Integer idKasir) {
        this.idKasir = idKasir;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public void setNamaKasir(String namaKasir) {
        this.namaKasir = namaKasir;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public double getUangBayar() {
        return uangBayar;
    }

    public void setUangBayar(double uangBayar) {
        this.uangBayar = uangBayar;
    }

    public double getUangKembalian() {
        return uangKembalian;
    }

    public void setUangKembalian(double uangKembalian) {
        this.uangKembalian = uangKembalian;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public void setMetodeBayar(String metodeBayar) {
        this.metodeBayar = metodeBayar;
    }

    public String getStatusPesanan() {
        return statusPesanan;
    }

    public void setStatusPesanan(String statusPesanan) {
        this.statusPesanan = statusPesanan;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
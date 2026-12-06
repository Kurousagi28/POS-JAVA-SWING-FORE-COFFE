package model;

import java.sql.Timestamp;

public class User {
    private int idUser;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String role; // "ADMIN" atau "KASIR"
    private boolean isActive;
    private Timestamp createdAt;

    public User() {}

    public User(int idUser, String username, String passwordHash, String namaLengkap, String role, boolean isActive, Timestamp createdAt) {
        this.idUser = idUser;
        this.username = username;
        this.passwordHash = passwordHash;
        this.namaLengkap = namaLengkap;
        this.role = role;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return namaLengkap + " (" + role + ")";
    }
}
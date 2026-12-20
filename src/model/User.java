package model;

import dao.PasswordUtil;

/**
 * User = induk dari Owner, Dokter, dan Admin (pewarisan / inheritance).
 * Data yang sama (nama, username, dst.) cukup ditulis di sini sekali saja.
 *
 * abstract artinya class ini tidak boleh dibuat langsung (new User(...) error),
 * hanya boleh lewat anaknya. Method abstract (getInfo) WAJIB ditulis ulang oleh anak.
 *
 * Catatan: field password selalu berisi HASH (SHA-256), bukan password asli.
 */
public abstract class User implements Autentikasi {
    // protected = bisa dipakai class ini dan anak-anaknya
    protected int idUser;
    protected String username;
    protected String password;
    protected String nama;
    protected String noTelepon;
    protected String role;

    protected User(int idUser, String username, String password,
                   String nama, String noTelepon, String role) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.nama = nama;
        this.noTelepon = noTelepon;
        this.role = role;
    }

    /** Mengecek apakah username dan password yang diketik cocok dengan akun ini. */
    @Override
    public boolean login(String username, String password) {
        return this.username.equals(username)
                && this.password.equals(PasswordUtil.hash(password));
    }

    /** Sesi login dikelola oleh class Main, jadi di sini tidak ada yang perlu dilakukan. */
    @Override
    public void logout() {
    }

    public String getRole() {
        return role;
    }

    /** Ringkasan singkat tentang user; isinya beda-beda tiap role. */
    public abstract String getInfo();

    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getNama() { return nama; }
    public String getNoTelepon() { return noTelepon; }
}

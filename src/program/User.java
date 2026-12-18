package program;
import java.sql.SQLException;

import dao.UserDAO;

public abstract class User implements Autentikasi {
    protected int idUser;
    protected String username;
    protected String password;
    protected String nama;
    protected String noTelepon;

    protected User(int idUser, String username, String password, String nama, String noTelepon) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.nama = nama;
        this.noTelepon = noTelepon;
    }

    @Override
    public boolean login(String username, String password) {
        try {
            return new UserDAO().login(username, password) != null;
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public void logout() { return ;}/* sesi dikelola oleh Main */

    public abstract String getRole();

    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getNama() { return nama; }
    public String getNoTelepon() { return noTelepon; }
}
package program;

public class Admin extends User {

    public Admin(int idUser, String username, String password, String nama, String noTelepon) {
        super(idUser, username, password, nama, noTelepon);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}

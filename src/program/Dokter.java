package program;

public class Dokter extends User {

    public Dokter(int idUser, String username, String password, String nama, String noTelepon) {
        super(idUser, username, password, nama, noTelepon);
    }

    @Override public String getRole() { return "DOKTER"; }
}

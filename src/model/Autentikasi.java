package model;

/**
 * INTERFACE = daftar "kemampuan" yang wajib dimiliki sebuah class.
 * Siapa pun yang mengimplementasikan Autentikasi harus punya login() dan logout().
 * Di program ini yang mengimplementasikannya adalah class User.
 */
public interface Autentikasi {
    boolean login(String username, String password);

    void logout();
}

package tokosembako.model;

public class Admin {

    private int idAdmin;
    private String username;
    private String passwordHash;
    private String nama;

    public Admin() {
    }

    public Admin(int idAdmin, String username, String passwordHash, String nama) {
        this.idAdmin = idAdmin;
        this.username = username;
        this.passwordHash = passwordHash;
        this.nama = nama;
    }

    public int getIdAdmin() { return idAdmin; }
    public void setIdAdmin(int idAdmin) { this.idAdmin = idAdmin; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
}

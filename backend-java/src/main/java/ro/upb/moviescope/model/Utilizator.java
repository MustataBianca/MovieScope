package ro.upb.moviescope.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Utilizatori")
public class Utilizator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nume_utilizator", nullable = false, unique = true)
    private String numeUtilizator;

    @Column(name = "email")
    private String email;

    @Column(name = "parola_criptata")
    private String parolaCriptata;

    @Column(name = "rol", nullable = false, length = 50)
    private String rol = "UTILIZATOR";

    @Column(name = "este_import_tmdb")
    private Boolean esteImportTmdb = false;

    public Utilizator() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNumeUtilizator() { return numeUtilizator; }
    public void setNumeUtilizator(String numeUtilizator) { this.numeUtilizator = numeUtilizator; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getParolaCriptata() { return parolaCriptata; }
    public void setParolaCriptata(String parolaCriptata) { this.parolaCriptata = parolaCriptata; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Boolean getEsteImportTmdb() { return esteImportTmdb; }
    public void setEsteImportTmdb(Boolean esteImportTmdb) { this.esteImportTmdb = esteImportTmdb; }
}
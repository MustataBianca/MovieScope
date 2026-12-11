package ro.upb.moviescope.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Colectii")
public class Colectie {

    @Id
    private Integer id;

    @Column(name = "nume", nullable = false)
    private String nume;

    @Column(name = "cale_poster")
    private String calePoster;

    public Colectie() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public String getCalePoster() { return calePoster; }
    public void setCalePoster(String calePoster) { this.calePoster = calePoster; }
}
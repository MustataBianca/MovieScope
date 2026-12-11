package ro.upb.moviescope.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Genuri")
public class Gen {

    @Id
    private Integer id;

    @Column(name = "nume", nullable = false, length = 100)
    private String nume;

    public Gen() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }
}
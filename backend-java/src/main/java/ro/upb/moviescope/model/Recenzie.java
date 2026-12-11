package ro.upb.moviescope.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Recenzii")
public class Recenzie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_film", nullable = false)
    private Film film;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_utilizator", nullable = false)
    private Utilizator utilizator;

    @Column(name = "numar_stele", nullable = false)
    private Integer numarStele;

    @Column(name = "continut", nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String continut;

    @Column(name = "status", nullable = false, length = 30)
    private String status = "APROBAT";

    @Column(name = "data_creare")
    private LocalDateTime dataCreare = LocalDateTime.now();

    public Recenzie() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public Utilizator getUtilizator() { return utilizator; }
    public void setUtilizator(Utilizator utilizator) { this.utilizator = utilizator; }

    public Integer getNumarStele() { return numarStele; }
    public void setNumarStele(Integer numarStele) { this.numarStele = numarStele; }

    public String getContinut() { return continut; }
    public void setContinut(String continut) { this.continut = continut; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getDataCreare() { return dataCreare; }
    public void setDataCreare(LocalDateTime dataCreare) { this.dataCreare = dataCreare; }
}
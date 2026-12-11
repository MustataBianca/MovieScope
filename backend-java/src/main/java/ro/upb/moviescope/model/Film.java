package ro.upb.moviescope.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Filme")
public class Film {

    @Id
    private Integer id;

    @Column(name = "titlu", nullable = false)
    private String titlu;

    @Column(name = "data_lansare")
    private LocalDate dataLansare;

    @Column(name = "descriere", columnDefinition = "NVARCHAR(MAX)")
    private String descriere;

    @Column(name = "medie_note")
    private Double medieNote;

    @Column(name = "numar_note")
    private Integer numarNote;

    @ManyToOne
    @JoinColumn(name = "id_colectie")
    private Colectie colectie;

    @ManyToMany
    @JoinTable(
            name = "FilmeGenuri",
            joinColumns = @JoinColumn(name = "id_film"),
            inverseJoinColumns = @JoinColumn(name = "id_gen")
    )
    private Set<Gen> genuri = new HashSet<>();

    public Film() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitlu() { return titlu; }
    public void setTitlu(String titlu) { this.titlu = titlu; }

    public LocalDate getDataLansare() { return dataLansare; }
    public void setDataLansare(LocalDate dataLansare) { this.dataLansare = dataLansare; }

    public String getDescriere() { return descriere; }
    public void setDescriere(String descriere) { this.descriere = descriere; }

    public Double getMedieNote() { return medieNote; }
    public void setMedieNote(Double medieNote) { this.medieNote = medieNote; }

    public Integer getNumarNote() { return numarNote; }
    public void setNumarNote(Integer numarNote) { this.numarNote = numarNote; }

    public Colectie getColectie() { return colectie; }
    public void setColectie(Colectie colectie) { this.colectie = colectie; }

    public Set<Gen> getGenuri() { return genuri; }
    public void setGenuri(Set<Gen> genuri) { this.genuri = genuri; }
}
package ro.upb.moviescope.repozitoriu;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.upb.moviescope.model.Film;

import java.util.List;

public interface RepozitoriuFilm extends JpaRepository<Film, Integer> {

    @Query(value = "SELECT * FROM Filme " +
            "WHERE LOWER(titlu) LIKE LOWER(CONCAT('%', :titlu, '%')) " +
            "AND medie_note >= :notaMinima " +
            "ORDER BY medie_note DESC", nativeQuery = true)
    List<Film> cautaFilmeDupaTitluSiNota(@Param("titlu") String titlu, @Param("notaMinima") Double notaMinima);

    @Query(value = "SELECT DISTINCT f.* FROM Filme f " +
            "JOIN FilmeGenuri fg ON f.id = fg.id_film " +
            "JOIN Genuri g ON fg.id_gen = g.id " +
            "WHERE g.nume = :numeGen " +
            "ORDER BY f.medie_note DESC", nativeQuery = true)
    List<Film> gasesteFilmeDupaGen(@Param("numeGen") String numeGen);

    @Query(value = "SELECT DISTINCT f.* FROM Filme f " +
            "JOIN FilmeGenuri fg ON f.id = fg.id_film " +
            "JOIN Genuri g ON fg.id_gen = g.id " +
            "WHERE g.nume = :numeGen AND f.medie_note >= :notaMinima " +
            "ORDER BY f.medie_note DESC", nativeQuery = true)
    List<Film> gasesteFilmeDupaGenSiNota(@Param("numeGen") String numeGen, @Param("notaMinima") Double notaMinima);

    @Query(value = "SELECT f.* FROM Filme f " +
            "JOIN Colectii c ON f.id_colectie = c.id " +
            "ORDER BY c.nume ASC, f.data_lansare ASC", nativeQuery = true)
    List<Film> gasesteFilmeDinColectii();

    @Query(value = "SELECT * FROM Filme " +
            "WHERE YEAR(data_lansare) >= :anMinim " +
            "AND medie_note > (SELECT AVG(medie_note) FROM Filme WHERE numar_note > 0) " +
            "ORDER BY medie_note DESC", nativeQuery = true)
    List<Film> gasesteFilmePesteMediaGenerala(@Param("anMinim") Integer anMinim);

    @Query(value = "SELECT * FROM Filme " +
            "WHERE id IN (SELECT DISTINCT id_film FROM Recenzii WHERE numar_stele = 5 AND status = 'APROBAT') " +
            "ORDER BY medie_note DESC", nativeQuery = true)
    List<Film> gasesteFilmeCuRecenziiDeCinciStele();

    @Query(value = "SELECT g.nume, COUNT(fg.id_film) AS total_filme, ROUND(AVG(f.medie_note), 2) AS medie_gen " +
            "FROM Genuri g " +
            "JOIN FilmeGenuri fg ON g.id = fg.id_gen " +
            "JOIN Filme f ON fg.id_film = f.id " +
            "GROUP BY g.nume " +
            "HAVING COUNT(fg.id_film) >= :minimFilme " +
            "ORDER BY medie_gen DESC", nativeQuery = true)
    List<Object[]> obtineStatisticiGenuri(@Param("minimFilme") Integer minimFilme);
}
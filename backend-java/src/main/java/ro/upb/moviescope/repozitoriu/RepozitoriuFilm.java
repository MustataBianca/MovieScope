package ro.upb.moviescope.repozitoriu;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.upb.moviescope.model.Film;

import java.util.List;

public interface RepozitoriuFilm extends JpaRepository<Film, Integer> {

    // Interogare simpla 1 (cu parametru variabil): Filme dintr-un anumit gen (JOIN + WHERE)
    @Query(value = """
            SELECT f.* FROM Filme f
            JOIN FilmeGenuri fg ON f.id = fg.id_film
            JOIN Genuri g ON fg.id_gen = g.id
            WHERE g.nume LIKE %:numeGen%
            ORDER BY f.medie_note DESC
            """, nativeQuery = true)
    List<Film> gasesteFilmeDupaGen(@Param("numeGen") String numeGen);

    // Interogare simpla 2 (cu parametru variabil): Cautare filme dupa titlu si nota minima
    @Query(value = """
            SELECT f.* FROM Filme f
            LEFT JOIN Colectii c ON f.id_colectie = c.id
            WHERE f.titlu LIKE %:titlu% AND f.medie_note >= :notaMinima
            """, nativeQuery = true)
    List<Film> cautaFilmeDupaTitluSiNota(@Param("titlu") String titlu, @Param("notaMinima") Double notaMinima);

    // Interogare simpla 3: Filme care apartin unei colectii/francize (INNER JOIN + WHERE)
    @Query(value = """
            SELECT f.* FROM Filme f
            INNER JOIN Colectii c ON f.id_colectie = c.id
            WHERE c.nume IS NOT NULL
            ORDER BY c.nume ASC, f.data_lansare ASC
            """, nativeQuery = true)
    List<Film> gasesteFilmeDinColectii();

    // Interogare complexa 1 (cu parametru variabil): Filme cu media notelor peste media generala a filmelor lansate dupa un an dat
    @Query(value = """
            SELECT f.* FROM Filme f
            WHERE YEAR(f.data_lansare) >= :anMinim
              AND f.medie_note > (
                  SELECT AVG(f2.medie_note)
                  FROM Filme f2
                  WHERE f2.numar_note > 100
              )
            ORDER BY f.medie_note DESC
            """, nativeQuery = true)
    List<Film> gasesteFilmePesteMediaGenerala(@Param("anMinim") Integer anMinim);

    // Interogare complexa 2: Statistici pe genuri (GROUP BY + HAVING + functii agregat)
    @Query(value = """
            SELECT g.nume AS numeGen, COUNT(f.id) AS totalFilme, ROUND(AVG(f.medie_note), 2) AS medieGen
            FROM Genuri g
            JOIN FilmeGenuri fg ON g.id = fg.id_gen
            JOIN Filme f ON fg.id_film = f.id
            GROUP BY g.id, g.nume
            HAVING COUNT(f.id) >= :minimFilme
            ORDER BY medieGen DESC
            """, nativeQuery = true)
    List<Object[]> obtineStatisticiGenuri(@Param("minimFilme") Integer minimFilme);

    // Interogare complexa 3: Filme care au primit cel putin o recenzie aprobata cu 5 stele (subcerere corelata / IN)
    @Query(value = """
            SELECT f.* FROM Filme f
            WHERE f.id IN (
                SELECT r.id_film FROM Recenzii r
                WHERE r.status = 'APROBAT'
                GROUP BY r.id_film
                HAVING MAX(r.numar_stele) = 5 AND COUNT(r.id) >= 1
            )
            """, nativeQuery = true)
    List<Film> gasesteFilmeCuRecenziiDeCinciStele();
}
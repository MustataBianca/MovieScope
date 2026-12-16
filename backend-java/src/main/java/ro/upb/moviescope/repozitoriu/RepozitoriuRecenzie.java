package ro.upb.moviescope.repozitoriu;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import ro.upb.moviescope.model.Recenzie;

import java.util.List;

public interface RepozitoriuRecenzie extends JpaRepository<Recenzie, Integer> {

    // Interogare simpla 4: Recenziile aprobate ale unui film, impreuna cu autorul (JOIN + WHERE)
    @Query(value = """
            SELECT r.* FROM Recenzii r
            JOIN Filme f ON r.id_film = f.id
            JOIN Utilizatori u ON r.id_utilizator = u.id
            WHERE f.titlu LIKE %:titluFilm% AND r.status = 'APROBAT'
            ORDER BY r.data_creare DESC
            """, nativeQuery = true)
    List<Recenzie> gasesteRecenziiAprobateDupaFilm(@Param("titluFilm") String titluFilm);

    // Interogare simpla 5: Recenziile aflate in asteptare (warning-uri 1-2 stele pentru Moderator)
    @Query(value = """
            SELECT r.* FROM Recenzii r
            JOIN Filme f ON r.id_film = f.id
            JOIN Utilizatori u ON r.id_utilizator = u.id
            WHERE r.status = 'IN_ASTEPTARE'
            ORDER BY r.data_creare ASC
            """, nativeQuery = true)
    List<Recenzie> gasesteRecenziiInAsteptare();

    // Interogare simpla 6: Recenziile scrise de un anumit utilizator
    @Query(value = """
            SELECT r.* FROM Recenzii r
            JOIN Utilizatori u ON r.id_utilizator = u.id
            WHERE u.nume_utilizator = :numeUtilizator
            ORDER BY r.data_creare DESC
            """, nativeQuery = true)
    List<Recenzie> gasesteRecenziiUtilizator(@Param("numeUtilizator") String numeUtilizator);

    // Interogare complexa 4: Utilizatorii activi care au scris mai multe recenzii decat media pe utilizator
    @Query(value = """
            SELECT u.nume_utilizator, COUNT(r.id) AS numarRecenzii, ROUND(AVG(CAST(r.numar_stele AS FLOAT)), 2) AS medieStele
            FROM Utilizatori u
            JOIN Recenzii r ON u.id = r.id_utilizator
            WHERE r.status = 'APROBAT'
            GROUP BY u.id, u.nume_utilizator
            HAVING COUNT(r.id) > (
                SELECT AVG(CAST(contor AS FLOAT))
                FROM (
                    SELECT COUNT(id) AS contor FROM Recenzii GROUP BY id_utilizator
                ) subcerere
            )
            ORDER BY numarRecenzii DESC
            """, nativeQuery = true)
    List<Object[]> gasesteUtilizatoriActivi();

    @Modifying
    @Transactional
    @Query(value = "UPDATE Recenzii SET status = :statusNou WHERE id = :idRecenzie", nativeQuery = true)
    void actualizeazaStatusRecenzie(@Param("idRecenzie") Integer idRecenzie, @Param("statusNou") String statusNou);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM Recenzii WHERE id_utilizator = :idUtilizator", nativeQuery = true)
    void stergeRecenziiDupaUtilizator(@Param("idUtilizator") Integer idUtilizator);
}
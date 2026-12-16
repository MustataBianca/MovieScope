package ro.upb.moviescope.repozitoriu;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import ro.upb.moviescope.model.Utilizator;

import java.util.List;
import java.util.Optional;

public interface RepozitoriuUtilizator extends JpaRepository<Utilizator, Integer> {

    @Query(value = "SELECT * FROM Utilizatori WHERE nume_utilizator = :numeUtilizator", nativeQuery = true)
    Optional<Utilizator> gasesteDupaNumeUtilizator(@Param("numeUtilizator") String numeUtilizator);

    @Query(value = "SELECT * FROM Utilizatori WHERE este_import_tmdb = 0", nativeQuery = true)
    List<Utilizator> gasesteUtilizatoriAplicatie();

    @Modifying
    @Transactional
    @Query(value = "UPDATE Utilizatori SET rol = :rolNou WHERE id = :idUtilizator", nativeQuery = true)
    void actualizeazaRolUtilizator(@Param("idUtilizator") Integer idUtilizator, @Param("rolNou") String rolNou);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM Utilizatori WHERE id = :idUtilizator AND este_import_tmdb = 0", nativeQuery = true)
    void stergeUtilizatorDupaId(@Param("idUtilizator") Integer idUtilizator);
}
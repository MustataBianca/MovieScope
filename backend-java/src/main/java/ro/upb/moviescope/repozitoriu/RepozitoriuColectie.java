package ro.upb.moviescope.repozitoriu;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.upb.moviescope.model.Colectie;

public interface RepozitoriuColectie extends JpaRepository<Colectie, Integer> {
}
package ro.upb.moviescope.repozitoriu;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.upb.moviescope.model.Gen;

public interface RepozitoriuGen extends JpaRepository<Gen, Integer> {
}
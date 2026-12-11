package ro.upb.moviescope.serviciu;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ro.upb.moviescope.model.Utilizator;
import ro.upb.moviescope.repozitoriu.RepozitoriuUtilizator;

import java.util.Collections;

@Service
public class ServiciuDetaliiUtilizator implements UserDetailsService {

    private final RepozitoriuUtilizator repozitoriuUtilizator;

    public ServiciuDetaliiUtilizator(RepozitoriuUtilizator repozitoriuUtilizator) {
        this.repozitoriuUtilizator = repozitoriuUtilizator;
    }

    @Override
    public UserDetails loadUserByUsername(String numeUtilizator) throws UsernameNotFoundException {
        Utilizator utilizator = repozitoriuUtilizator.gasesteDupaNumeUtilizator(numeUtilizator)
                .orElseThrow(() -> new UsernameNotFoundException("Utilizatorul nu a fost gasit: " + numeUtilizator));

        if (utilizator.getParolaCriptata() == null) {
            throw new UsernameNotFoundException("Acest cont este importat din TMDB si nu are parola setata.");
        }

        return new User(
                utilizator.getNumeUtilizator(),
                utilizator.getParolaCriptata(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + utilizator.getRol()))
        );
    }
}
package ro.upb.moviescope.serviciu;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ro.upb.moviescope.model.Utilizator;
import ro.upb.moviescope.repozitoriu.RepozitoriuUtilizator;

import java.util.List;
import java.util.Set;

@Service
public class ServiciuUtilizator {

    private final RepozitoriuUtilizator repozitoriuUtilizator;
    private final PasswordEncoder codificatorParola;

    public ServiciuUtilizator(RepozitoriuUtilizator repozitoriuUtilizator, PasswordEncoder codificatorParola) {
        this.repozitoriuUtilizator = repozitoriuUtilizator;
        this.codificatorParola = codificatorParola;
    }

    public Utilizator inregistreazaUtilizator(String numeUtilizator, String email, String parola) {
        if (numeUtilizator == null || numeUtilizator.trim().length() < 3) {
            throw new IllegalArgumentException("Numele de utilizator trebuie sa contina minimum 3 caractere.");
        }
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Adresa de email nu are un format valid.");
        }
        if (repozitoriuUtilizator.gasesteDupaNumeUtilizator(numeUtilizator.trim()).isPresent()) {
            throw new IllegalArgumentException("Acest nume de utilizator este deja folosit.");
        }

        valideazaComplexitateParola(parola);

        Utilizator utilizatorNou = new Utilizator();
        utilizatorNou.setNumeUtilizator(numeUtilizator.trim());
        utilizatorNou.setEmail(email.trim());
        utilizatorNou.setParolaCriptata(codificatorParola.encode(parola));
        utilizatorNou.setRol("UTILIZATOR");
        utilizatorNou.setEsteImportTmdb(false);

        return repozitoriuUtilizator.save(utilizatorNou);
    }

    private void valideazaComplexitateParola(String parola) {
        if (parola == null || parola.length() < 8) {
            throw new IllegalArgumentException("Parola trebuie sa contina minimum 8 caractere.");
        }
        boolean areLiteraMica = parola.chars().anyMatch(Character::isLowerCase);
        boolean areLiteraMare = parola.chars().anyMatch(Character::isUpperCase);
        boolean areCifra = parola.chars().anyMatch(Character::isDigit);
        boolean areCaracterSpecial = parola.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch));

        if (!areLiteraMica || !areLiteraMare || !areCifra || !areCaracterSpecial) {
            throw new IllegalArgumentException(
                    "Parola trebuie sa contina cel putin o litera mica, o litera mare, o cifra si un caracter special."
            );
        }
    }

    public List<Utilizator> obtineUtilizatoriAplicatie() {
        return repozitoriuUtilizator.gasesteUtilizatoriAplicatie();
    }

    public void schimbaRolUtilizator(Integer idUtilizator, String rolNou) {
        Set<String> roluriPermise = Set.of("UTILIZATOR", "MODERATOR", "ADMINISTRATOR");
        if (rolNou == null || !roluriPermise.contains(rolNou.toUpperCase())) {
            throw new IllegalArgumentException("Rol invalid. Rolurile permise sunt: UTILIZATOR, MODERATOR, ADMINISTRATOR.");
        }
        if (!repozitoriuUtilizator.existsById(idUtilizator)) {
            throw new IllegalArgumentException("Utilizatorul selectat nu exista.");
        }
        repozitoriuUtilizator.actualizeazaRolUtilizator(idUtilizator, rolNou.toUpperCase());
    }
}
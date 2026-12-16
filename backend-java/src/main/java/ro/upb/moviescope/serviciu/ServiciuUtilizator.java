package ro.upb.moviescope.serviciu;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.upb.moviescope.model.Utilizator;
import ro.upb.moviescope.repozitoriu.RepozitoriuRecenzie;
import ro.upb.moviescope.repozitoriu.RepozitoriuUtilizator;

import java.util.List;
import java.util.Set;

@Service
public class ServiciuUtilizator {

    private final RepozitoriuUtilizator repozitoriuUtilizator;
    private final RepozitoriuRecenzie repozitoriuRecenzie;
    private final PasswordEncoder codificatorParola;

    public ServiciuUtilizator(RepozitoriuUtilizator repozitoriuUtilizator,
                              RepozitoriuRecenzie repozitoriuRecenzie,
                              PasswordEncoder codificatorParola) {
        this.repozitoriuUtilizator = repozitoriuUtilizator;
        this.repozitoriuRecenzie = repozitoriuRecenzie;
        this.codificatorParola = codificatorParola;
    }

    public Utilizator inregistreazaUtilizator(String numeUtilizator, String email, String parola) {
        if (numeUtilizator == null || numeUtilizator.trim().length() < 3) {
            throw new IllegalArgumentException("Numele de utilizator trebuie sa contina minimum 3 caractere.");
        }
        if (repozitoriuUtilizator.gasesteDupaNumeUtilizator(numeUtilizator.trim()).isPresent()) {
            throw new IllegalArgumentException("Acest nume de utilizator este deja folosit.");
        }

        valideazaEmail(email);
        valideazaComplexitateParola(parola);

        Utilizator utilizatorNou = new Utilizator();
        utilizatorNou.setNumeUtilizator(numeUtilizator.trim());
        utilizatorNou.setEmail(email.trim());
        utilizatorNou.setParolaCriptata(codificatorParola.encode(parola));
        utilizatorNou.setRol("UTILIZATOR");
        utilizatorNou.setEsteImportTmdb(false);

        return repozitoriuUtilizator.save(utilizatorNou);
    }

    private void valideazaEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Adresa de email este obligatorie.");
        }
        String sablonEmail = "^[A-Za-z0-9._%+-]{2,}@[A-Za-z0-9.-]{2,}\\.[A-Za-z]{2,}$";
        if (!email.trim().matches(sablonEmail)) {
            throw new IllegalArgumentException(
                    "Email invalid! Trebuie sa contina minim 2 caractere inainte de @, minim 2 dupa @ si o extensie valida (ex. nume@domeniu.ro)."
            );
        }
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

    @Transactional
    public void stergeUtilizator(Integer idUtilizator, String numeAdminCurent) {
        Utilizator utilizator = repozitoriuUtilizator.findById(idUtilizator)
                .orElseThrow(() -> new IllegalArgumentException("Utilizatorul selectat nu exista."));

        if (utilizator.getNumeUtilizator().equals(numeAdminCurent)) {
            throw new IllegalArgumentException("Nu iti poti sterge propriul cont de administrator.");
        }

        repozitoriuRecenzie.stergeRecenziiDupaUtilizator(idUtilizator);
        repozitoriuUtilizator.stergeUtilizatorDupaId(idUtilizator);
    }
}
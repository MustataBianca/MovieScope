package ro.upb.moviescope.serviciu;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.upb.moviescope.model.Film;
import ro.upb.moviescope.model.Recenzie;
import ro.upb.moviescope.model.Utilizator;
import ro.upb.moviescope.repozitoriu.RepozitoriuFilm;
import ro.upb.moviescope.repozitoriu.RepozitoriuRecenzie;
import ro.upb.moviescope.repozitoriu.RepozitoriuUtilizator;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ServiciuRecenzie {

    private final RepozitoriuRecenzie repozitoriuRecenzie;
    private final RepozitoriuFilm repozitoriuFilm;
    private final RepozitoriuUtilizator repozitoriuUtilizator;

    private static final List<String> CUVINTE_INTERZISE = List.of(
            "gunoi", "mizerie", "idiot", "prostie", "teapa", "spam", "scam"
    );

    public ServiciuRecenzie(RepozitoriuRecenzie repozitoriuRecenzie,
                            RepozitoriuFilm repozitoriuFilm,
                            RepozitoriuUtilizator repozitoriuUtilizator) {
        this.repozitoriuRecenzie = repozitoriuRecenzie;
        this.repozitoriuFilm = repozitoriuFilm;
        this.repozitoriuUtilizator = repozitoriuUtilizator;
    }

    @Transactional
    public Recenzie adaugaRecenzie(Integer idFilm, String numeUtilizator, Integer numarStele, String continut) {
        valideazaDateRecenzie(numarStele, continut);

        Film film = repozitoriuFilm.findById(idFilm)
                .orElseThrow(() -> new IllegalArgumentException("Filmul selectat nu exista."));
        Utilizator utilizator = repozitoriuUtilizator.gasesteDupaNumeUtilizator(numeUtilizator)
                .orElseThrow(() -> new IllegalArgumentException("Utilizatorul nu a fost gasit."));

        Recenzie recenzie = new Recenzie();
        recenzie.setFilm(film);
        recenzie.setUtilizator(utilizator);
        recenzie.setNumarStele(numarStele);
        recenzie.setContinut(continut.trim());
        recenzie.setDataCreare(LocalDateTime.now());

        // Recenziile cu 1 sau 2 stele intra in asteptare pentru verificarea de catre Moderator
        if (numarStele <= 2) {
            recenzie.setStatus("IN_ASTEPTARE");
        } else {
            recenzie.setStatus("APROBAT");
            recalculeazaNotaFilm(film, numarStele);
        }

        return repozitoriuRecenzie.save(recenzie);
    }

    @Transactional
    public Recenzie actualizeazaRecenzie(Integer idRecenzie, String numeUtilizator, Integer numarStele, String continut) {
        valideazaDateRecenzie(numarStele, continut);

        Recenzie recenzie = repozitoriuRecenzie.findById(idRecenzie)
                .orElseThrow(() -> new IllegalArgumentException("Recenzia nu exista."));

        if (!recenzie.getUtilizator().getNumeUtilizator().equals(numeUtilizator)) {
            throw new IllegalArgumentException("Nu aveti dreptul sa modificati recenzia altui utilizator.");
        }

        recenzie.setNumarStele(numarStele);
        recenzie.setContinut(continut.trim());
        recenzie.setStatus(numarStele <= 2 ? "IN_ASTEPTARE" : "APROBAT");

        return repozitoriuRecenzie.save(recenzie);
    }

    @Transactional
    public void stergeRecenzie(Integer idRecenzie, String numeUtilizator, boolean esteModerator) {
        Recenzie recenzie = repozitoriuRecenzie.findById(idRecenzie)
                .orElseThrow(() -> new IllegalArgumentException("Recenzia nu exista."));

        if (!esteModerator && !recenzie.getUtilizator().getNumeUtilizator().equals(numeUtilizator)) {
            throw new IllegalArgumentException("Nu aveti dreptul sa stergeti aceasta recenzie.");
        }
        repozitoriuRecenzie.delete(recenzie);
    }

    public List<Recenzie> obtineWarninguriRecenzii() {
        return repozitoriuRecenzie.gasesteRecenziiInAsteptare();
    }

    @Transactional
    public void aprobaRecenzie(Integer idRecenzie) {
        Recenzie recenzie = repozitoriuRecenzie.findById(idRecenzie)
                .orElseThrow(() -> new IllegalArgumentException("Recenzia nu exista."));
        repozitoriuRecenzie.actualizeazaStatusRecenzie(idRecenzie, "APROBAT");
        recalculeazaNotaFilm(recenzie.getFilm(), recenzie.getNumarStele());
    }

    @Transactional
    public void respingeRecenzie(Integer idRecenzie) {
        if (!repozitoriuRecenzie.existsById(idRecenzie)) {
            throw new IllegalArgumentException("Recenzia nu exista.");
        }
        repozitoriuRecenzie.deleteById(idRecenzie);
    }

    private void valideazaDateRecenzie(Integer numarStele, String continut) {
        if (numarStele == null || numarStele < 1 || numarStele > 5) {
            throw new IllegalArgumentException("Numarul de stele trebuie sa fie intre 1 si 5.");
        }
        if (continut == null || continut.trim().length() < 5) {
            throw new IllegalArgumentException("Continutul recenziei trebuie sa aiba minimum 5 caractere.");
        }
        String textMic = continut.toLowerCase();
        for (String cuvantInterzis : CUVINTE_INTERZISE) {
            if (textMic.contains(cuvantInterzis)) {
                throw new IllegalArgumentException(
                        "Recenzia a fost respinsa automat deoarece contine termeni nepermisi."
                );
            }
        }
    }

    private void recalculeazaNotaFilm(Film film, Integer steleNoi) {
        int numarNoteCurent = film.getNumarNote() != null ? film.getNumarNote() : 0;
        double medieCurenta = film.getMedieNote() != null ? film.getMedieNote() : 0.0;
        // Convertim stelele (1-5) pe scara filmelor (2-10)
        double notaEchivalenta = steleNoi * 2.0;

        double medieNoua = ((medieCurenta * numarNoteCurent) + notaEchivalenta) / (numarNoteCurent + 1);
        film.setMedieNote(Math.round(medieNoua * 100.0) / 100.0);
        film.setNumarNote(numarNoteCurent + 1);
        repozitoriuFilm.save(film);
    }
}
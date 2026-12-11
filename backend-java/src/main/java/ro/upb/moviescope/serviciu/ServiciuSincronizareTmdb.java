package ro.upb.moviescope.serviciu;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import ro.upb.moviescope.model.Film;
import ro.upb.moviescope.model.Gen;
import ro.upb.moviescope.repozitoriu.RepozitoriuFilm;
import ro.upb.moviescope.repozitoriu.RepozitoriuGen;

import java.time.LocalDate;
import java.util.*;

@Service
public class ServiciuSincronizareTmdb {

    private final RepozitoriuFilm repozitoriuFilm;
    private final RepozitoriuGen repozitoriuGen;
    private final RestClient clientHttp;

    @Value("${tmdb.api.token}")
    private String tokenApi;

    @Value("${tmdb.api.url}")
    private String urlBazaApi;

    private int paginaCurentaImport = 26; // Primele 25 pagini au fost importate initial

    public ServiciuSincronizareTmdb(RepozitoriuFilm repozitoriuFilm, RepozitoriuGen repozitoriuGen) {
        this.repozitoriuFilm = repozitoriuFilm;
        this.repozitoriuGen = repozitoriuGen;
        this.clientHttp = RestClient.create();
    }

    // Ruleaza automat in fiecare zi de luni la ora 00:00
    @Scheduled(cron = "0 0 0 * * MON")
    public void sincronizareAutomataSaptamanala() {
        importaPaginaFilmeNoi();
    }

    @SuppressWarnings("unchecked")
    public int importaPaginaFilmeNoi() {
        Map<String, Object> raspuns = clientHttp.get()
                .uri(urlBazaApi + "/movie/popular?language=en-US&page=" + paginaCurentaImport)
                .header("Authorization", "Bearer " + tokenApi)
                .header("accept", "application/json")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (raspuns == null || !raspuns.containsKey("results")) {
            throw new IllegalStateException("Nu s-au putut prelua datele de la API-ul TMDB.");
        }

        List<?> rezultateBrute = (List<?>) raspuns.get("results");
        int filmeAdaugate = 0;

        for (Object element : rezultateBrute) {
            Map<String, Object> dateFilm = (Map<String, Object>) element;
            Integer idFilm = (Integer) dateFilm.get("id");
            if (idFilm == null || repozitoriuFilm.existsById(idFilm)) {
                continue;
            }

            Film film = new Film();
            film.setId(idFilm);
            film.setTitlu((String) dateFilm.get("title"));
            film.setDescriere((String) dateFilm.get("overview"));

            Object medieObj = dateFilm.get("vote_average");
            film.setMedieNote(medieObj instanceof Number ? ((Number) medieObj).doubleValue() : 0.0);

            Object numarObj = dateFilm.get("vote_count");
            film.setNumarNote(numarObj instanceof Number ? ((Number) numarObj).intValue() : 0);

            String dataLansareStr = (String) dateFilm.get("release_date");
            if (dataLansareStr != null && !dataLansareStr.isBlank()) {
                film.setDataLansare(LocalDate.parse(dataLansareStr));
            }

            List<Integer> idGenuri = (List<Integer>) dateFilm.get("genre_ids");
            if (idGenuri != null) {
                Set<Gen> genuriFilm = new HashSet<>();
                for (Integer idGen : idGenuri) {
                    repozitoriuGen.findById(idGen).ifPresent(genuriFilm::add);
                }
                film.setGenuri(genuriFilm);
            }

            repozitoriuFilm.save(film);
            filmeAdaugate++;
        }

        paginaCurentaImport++;
        return filmeAdaugate;
    }
}
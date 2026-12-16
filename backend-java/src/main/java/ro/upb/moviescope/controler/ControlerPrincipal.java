package ro.upb.moviescope.controler;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.upb.moviescope.model.Film;
import ro.upb.moviescope.model.Recenzie;
import ro.upb.moviescope.repozitoriu.RepozitoriuFilm;
import ro.upb.moviescope.repozitoriu.RepozitoriuGen;
import ro.upb.moviescope.repozitoriu.RepozitoriuRecenzie;
import ro.upb.moviescope.serviciu.ServiciuRecenzie;

import java.util.List;
import java.util.Map;

@Controller
public class ControlerPrincipal {

    private final RepozitoriuFilm repozitoriuFilm;
    private final RepozitoriuGen repozitoriuGen;
    private final RepozitoriuRecenzie repozitoriuRecenzie;
    private final ServiciuRecenzie serviciuRecenzie;

    public ControlerPrincipal(RepozitoriuFilm repozitoriuFilm,
                              RepozitoriuGen repozitoriuGen,
                              RepozitoriuRecenzie repozitoriuRecenzie,
                              ServiciuRecenzie serviciuRecenzie) {
        this.repozitoriuFilm = repozitoriuFilm;
        this.repozitoriuGen = repozitoriuGen;
        this.repozitoriuRecenzie = repozitoriuRecenzie;
        this.serviciuRecenzie = serviciuRecenzie;
    }

    @GetMapping("/")
    public String paginaCatalog(@RequestParam(required = false) String titlu,
                                @RequestParam(required = false) Double notaMinima,
                                @RequestParam(required = false) String gen,
                                @RequestParam(required = false) String filtruSpecial,
                                @RequestParam(required = false, defaultValue = "2020") Integer anMinim,
                                @RequestParam(required = false, defaultValue = "1") Integer minimFilmeGen,
                                Authentication autentificare,
                                Model model) {

        List<Film> filme;
        String titluSectiune = "Toate filmele din catalog";

        if ("colectii".equals(filtruSpecial)) {
            filme = repozitoriuFilm.gasesteFilmeDinColectii();
            titluSectiune = "Filme care apartin unei francize / colectii";
        } else if ("pesteMedia".equals(filtruSpecial)) {
            filme = repozitoriuFilm.gasesteFilmePesteMediaGenerala(anMinim);
            titluSectiune = "Filme lansate din " + anMinim + " peste media generala";
        } else if ("cinciStele".equals(filtruSpecial)) {
            filme = repozitoriuFilm.gasesteFilmeCuRecenziiDeCinciStele();
            titluSectiune = "Filme apreciate cu recenzii aprobate de 5 stele";
        } else if (gen != null && !gen.isBlank() && notaMinima != null) {
            filme = repozitoriuFilm.gasesteFilmeDupaGenSiNota(gen.trim(), notaMinima);
            titluSectiune = "Filme din genul " + gen + " cu nota >= " + notaMinima;
        } else if (gen != null && !gen.isBlank()) {
            filme = repozitoriuFilm.gasesteFilmeDupaGen(gen.trim());
            titluSectiune = "Filme din genul: " + gen;
        } else if ((titlu != null && !titlu.isBlank()) || notaMinima != null) {
            String textCautat = (titlu != null) ? titlu.trim() : "";
            double nota = (notaMinima != null) ? notaMinima : 0.0;
            filme = repozitoriuFilm.cautaFilmeDupaTitluSiNota(textCautat, nota);
            titluSectiune = "Rezultate cautare";
        } else {
            filme = repozitoriuFilm.findAll();
        }

        model.addAttribute("filme", filme);
        model.addAttribute("titluSectiune", titluSectiune);
        model.addAttribute("genuri", repozitoriuGen.findAll());
        model.addAttribute("statisticiGenuri", repozitoriuFilm.obtineStatisticiGenuri(minimFilmeGen));
        model.addAttribute("utilizatoriActivi", repozitoriuRecenzie.gasesteUtilizatoriActivi());
        model.addAttribute("numeUtilizator", autentificare.getName());
        model.addAttribute("roluri", autentificare.getAuthorities().toString());
        model.addAttribute("anMinim", anMinim);
        model.addAttribute("minimFilmeGen", minimFilmeGen);

        return "index";
    }

    @GetMapping("/film/{id}")
    public String detaliiFilm(@PathVariable Integer id,
                              Authentication autentificare,
                              Model model) {
        Film film = repozitoriuFilm.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Filmul nu a fost gasit."));

        List<Recenzie> recenziiAprobate = repozitoriuRecenzie.gasesteRecenziiAprobateDupaFilm(film.getTitlu());
        List<Recenzie> recenziileMele = repozitoriuRecenzie.gasesteRecenziiUtilizator(autentificare.getName());

        model.addAttribute("film", film);
        model.addAttribute("recenzii", recenziiAprobate);
        model.addAttribute("recenziileMele", recenziileMele);
        model.addAttribute("numeUtilizator", autentificare.getName());
        return "detalii-film";
    }

    @PostMapping("/film/{id}/recenzie")
    public String adaugaRecenzieWeb(@PathVariable Integer id,
                                    @RequestParam(required = false) Integer numarStele,
                                    @RequestParam(required = false) String continut,
                                    Authentication autentificare,
                                    RedirectAttributes redirectAttributes) {
        try {
            Recenzie salvata = serviciuRecenzie.adaugaRecenzie(id, autentificare.getName(), numarStele, continut);
            if ("IN_ASTEPTARE".equals(salvata.getStatus())) {
                redirectAttributes.addFlashAttribute("mesajInfo",
                        "Recenzia cu " + numarStele + " stele a fost trimisa spre verificare catre un Moderator.");
            } else {
                redirectAttributes.addFlashAttribute("mesajSucces", "Recenzia a fost publicata cu succes!");
            }
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mesajEroare", ex.getMessage());
        }
        return "redirect:/film/" + id;
    }

    @PostMapping("/recenzii/{idRecenzie}/editeaza")
    public String editeazaRecenzieWeb(@PathVariable Integer idRecenzie,
                                      @RequestParam Integer idFilm,
                                      @RequestParam(required = false) Integer numarStele,
                                      @RequestParam(required = false) String continut,
                                      Authentication autentificare,
                                      RedirectAttributes redirectAttributes) {
        try {
            serviciuRecenzie.actualizeazaRecenzie(idRecenzie, autentificare.getName(), numarStele, continut);
            redirectAttributes.addFlashAttribute("mesajSucces", "Recenzia a fost actualizata.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mesajEroare", ex.getMessage());
        }
        return "redirect:/film/" + idFilm;
    }

    @PostMapping("/recenzii/{idRecenzie}/sterge")
    public String stergeRecenzieWeb(@PathVariable Integer idRecenzie,
                                    @RequestParam Integer idFilm,
                                    Authentication autentificare,
                                    RedirectAttributes redirectAttributes) {
        boolean esteModerator = autentificare.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MODERATOR"));
        try {
            serviciuRecenzie.stergeRecenzie(idRecenzie, autentificare.getName(), esteModerator);
            redirectAttributes.addFlashAttribute("mesajSucces", "Recenzia a fost stearsa.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mesajEroare", ex.getMessage());
        }
        return "redirect:/film/" + idFilm;
    }

    // --- Endpoint-uri REST pentru testare in Postman ---

    @GetMapping("/api/filme")
    @ResponseBody
    public ResponseEntity<?> listaFilmeRest(@RequestParam(required = false) String gen) {
        if (gen != null && !gen.isBlank()) {
            return ResponseEntity.ok(repozitoriuFilm.gasesteFilmeDupaGen(gen));
        }
        return ResponseEntity.ok(repozitoriuFilm.findAll());
    }

    @PostMapping("/api/recenzii")
    @ResponseBody
    public ResponseEntity<?> adaugaRecenzieRest(@RequestBody Map<String, Object> corp,
                                                Authentication autentificare) {
        Integer idFilm = Integer.valueOf(corp.get("idFilm").toString());
        Integer numarStele = corp.get("numarStele") != null ? Integer.valueOf(corp.get("numarStele").toString()) : null;
        String continut = corp.get("continut") != null ? corp.get("continut").toString() : null;

        Recenzie recenzie = serviciuRecenzie.adaugaRecenzie(idFilm, autentificare.getName(), numarStele, continut);
        return ResponseEntity.ok(Map.of(
                "id", recenzie.getId(),
                "status", recenzie.getStatus(),
                "numarStele", recenzie.getNumarStele(),
                "continut", recenzie.getContinut()
        ));
    }

    @PutMapping("/api/recenzii/{id}")
    @ResponseBody
    public ResponseEntity<?> actualizeazaRecenzieRest(@PathVariable Integer id,
                                                      @RequestBody Map<String, Object> corp,
                                                      Authentication autentificare) {
        Integer numarStele = corp.get("numarStele") != null ? Integer.valueOf(corp.get("numarStele").toString()) : null;
        String continut = corp.get("continut") != null ? corp.get("continut").toString() : null;

        Recenzie recenzie = serviciuRecenzie.actualizeazaRecenzie(id, autentificare.getName(), numarStele, continut);
        return ResponseEntity.ok(Map.of(
                "mesaj", "Recenzie actualizata",
                "status", recenzie.getStatus()
        ));
    }

    @DeleteMapping("/api/recenzii/{id}")
    @ResponseBody
    public ResponseEntity<?> stergeRecenzieRest(@PathVariable Integer id, Authentication autentificare) {
        boolean esteModerator = autentificare.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MODERATOR"));
        serviciuRecenzie.stergeRecenzie(id, autentificare.getName(), esteModerator);
        return ResponseEntity.ok(Map.of("mesaj", "Recenzie stearsa cu succes."));
    }
}
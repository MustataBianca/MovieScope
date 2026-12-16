package ro.upb.moviescope.controler;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.upb.moviescope.serviciu.ServiciuRecenzie;
import ro.upb.moviescope.serviciu.ServiciuSincronizareTmdb;

import java.util.Map;

@Controller
public class ControlerModerator {

    private final ServiciuRecenzie serviciuRecenzie;
    private final ServiciuSincronizareTmdb serviciuSincronizareTmdb;

    public ControlerModerator(ServiciuRecenzie serviciuRecenzie,
                              ServiciuSincronizareTmdb serviciuSincronizareTmdb) {
        this.serviciuRecenzie = serviciuRecenzie;
        this.serviciuSincronizareTmdb = serviciuSincronizareTmdb;
    }

    @GetMapping("/moderator")
    public String panouModerator(Model model) {
        model.addAttribute("warninguri", serviciuRecenzie.obtineWarninguriRecenzii());
        return "moderator";
    }

    @PostMapping("/moderator/recenzii/{id}/aproba")
    public String aprobaRecenzieWeb(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        serviciuRecenzie.aprobaRecenzie(id);
        redirectAttributes.addFlashAttribute("mesajSucces", "Recenzia a fost aprobata si publicata.");
        return "redirect:/moderator";
    }

    @PostMapping("/moderator/recenzii/{id}/respinge")
    public String respingeRecenzieWeb(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        serviciuRecenzie.respingeRecenzie(id);
        redirectAttributes.addFlashAttribute("mesajSucces", "Recenzia a fost respinsa si eliminata.");
        return "redirect:/moderator";
    }

    @PostMapping("/moderator/sincronizeaza-tmdb")
    public String sincronizeazaTmdbWeb(RedirectAttributes redirectAttributes) {
        int adaugate = serviciuSincronizareTmdb.importaPaginaFilmeNoi();
        redirectAttributes.addFlashAttribute("mesajSucces",
                "Sincronizare TMDB finalizata! Au fost adaugate " + adaugate + " filme noi.");
        return "redirect:/moderator";
    }

    // --- Endpoint-uri REST pentru Postman ---

    @GetMapping("/api/moderator/warninguri")
    @ResponseBody
    public ResponseEntity<?> obtineWarninguriRest() {
        return ResponseEntity.ok(serviciuRecenzie.obtineWarninguriRecenzii());
    }

    @PostMapping("/api/moderator/sincronizeaza-tmdb")
    @ResponseBody
    public ResponseEntity<?> sincronizeazaTmdbRest() {
        int adaugate = serviciuSincronizareTmdb.importaPaginaFilmeNoi();
        return ResponseEntity.ok(Map.of(
                "mesaj", "Sincronizare TMDB realizata cu succes.",
                "filmeNoiAdaugate", adaugate
        ));
    }
}
package ro.upb.moviescope.controler;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.upb.moviescope.serviciu.ServiciuUtilizator;

import java.util.Map;

@Controller
public class ControlerAdmin {

    private final ServiciuUtilizator serviciuUtilizator;

    public ControlerAdmin(ServiciuUtilizator serviciuUtilizator) {
        this.serviciuUtilizator = serviciuUtilizator;
    }

    @GetMapping("/admin")
    public String panouAdmin(Model model) {
        model.addAttribute("utilizatori", serviciuUtilizator.obtineUtilizatoriAplicatie());
        return "admin";
    }

    @PostMapping("/admin/utilizatori/{id}/rol")
    public String schimbaRolWeb(@PathVariable Integer id,
                                @RequestParam String rolNou,
                                RedirectAttributes redirectAttributes) {
        try {
            serviciuUtilizator.schimbaRolUtilizator(id, rolNou);
            redirectAttributes.addFlashAttribute("mesajSucces", "Rolul utilizatorului a fost actualizat.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mesajEroare", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/utilizatori/{id}/sterge")
    public String stergeUtilizatorWeb(@PathVariable Integer id,
                                      Authentication autentificare,
                                      RedirectAttributes redirectAttributes) {
        try {
            serviciuUtilizator.stergeUtilizator(id, autentificare.getName());
            redirectAttributes.addFlashAttribute("mesajSucces", "Contul utilizatorului a fost sters.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mesajEroare", ex.getMessage());
        }
        return "redirect:/admin";
    }

    // --- Endpoint-uri REST pentru Postman ---

    @PutMapping("/api/admin/utilizatori/{id}/rol")
    @ResponseBody
    public ResponseEntity<?> schimbaRolRest(@PathVariable Integer id, @RequestBody Map<String, String> corp) {
        serviciuUtilizator.schimbaRolUtilizator(id, corp.get("rolNou"));
        return ResponseEntity.ok(Map.of("mesaj", "Rol actualizat cu succes."));
    }

    @DeleteMapping("/api/admin/utilizatori/{id}")
    @ResponseBody
    public ResponseEntity<?> stergeUtilizatorRest(@PathVariable Integer id, Authentication autentificare) {
        serviciuUtilizator.stergeUtilizator(id, autentificare.getName());
        return ResponseEntity.ok(Map.of("mesaj", "Utilizator sters cu succes."));
    }
}
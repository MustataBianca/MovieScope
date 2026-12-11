package ro.upb.moviescope.controler;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ro.upb.moviescope.model.Utilizator;
import ro.upb.moviescope.serviciu.ServiciuUtilizator;

import java.util.Map;

@Controller
public class ControlerAutentificare {

    private final ServiciuUtilizator serviciuUtilizator;

    public ControlerAutentificare(ServiciuUtilizator serviciuUtilizator) {
        this.serviciuUtilizator = serviciuUtilizator;
    }

    @GetMapping("/login")
    public String paginaLogin() {
        return "login";
    }

    @GetMapping("/inregistrare")
    public String paginaInregistrare() {
        return "inregistrare";
    }

    @PostMapping("/inregistrare")
    public String proceseazaInregistrare(@RequestParam(required = false) String numeUtilizator,
                                         @RequestParam(required = false) String email,
                                         @RequestParam(required = false) String parola,
                                         Model model) {
        try {
            serviciuUtilizator.inregistreazaUtilizator(numeUtilizator, email, parola);
            return "redirect:/login?inregistrat";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("mesajEroare", ex.getMessage());
            model.addAttribute("numeUtilizator", numeUtilizator);
            model.addAttribute("email", email);
            return "inregistrare";
        }
    }

    // Endpoint REST pentru testarea validarilor in Postman
    @PostMapping("/api/autentificare/inregistrare")
    @ResponseBody
    public ResponseEntity<?> inregistrareRest(@RequestBody Map<String, String> dateCerere) {
        Utilizator utilizatorNou = serviciuUtilizator.inregistreazaUtilizator(
                dateCerere.get("numeUtilizator"),
                dateCerere.get("email"),
                dateCerere.get("parola")
        );
        return ResponseEntity.ok(Map.of(
                "mesaj", "Cont creat cu succes!",
                "utilizator", utilizatorNou.getNumeUtilizator(),
                "rol", utilizatorNou.getRol()
        ));
    }
}
package com.univ.pairgame.controller;

import com.univ.pairgame.model.Player;
import com.univ.pairgame.repository.PlayerRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Contrôleur pour gérer l'inscription, la connexion et la déconnexion.
 */
@Controller
public class AuthController {

    @Autowired
    private PlayerRepository playerRepository;

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        Optional<Player> playerOpt = playerRepository.findByUsername(username);
        if (playerOpt.isPresent() && playerOpt.get().getPassword().equals(password)) {
            session.setAttribute("player", playerOpt.get());
            return "redirect:/";
        }
        model.addAttribute("error", "Nom d'utilisateur ou mot de passe incorrect");
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(@RequestParam String username, @RequestParam String password, Model model) {
        if (playerRepository.findByUsername(username).isPresent()) {
            model.addAttribute("error", "Ce nom d'utilisateur est déjà pris.");
            return "register";
        }
        Player newPlayer = new Player(username, password);
        playerRepository.save(newPlayer);
        model.addAttribute("success", "Inscription réussie ! Vous pouvez maintenant vous connecter.");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}

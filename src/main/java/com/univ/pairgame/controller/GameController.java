package com.univ.pairgame.controller;

import com.univ.pairgame.model.GameState;
import com.univ.pairgame.model.Player;
import com.univ.pairgame.repository.GameStateRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Contrôleur principal pour la gestion du jeu et de la navigation.
 */
@Controller
public class GameController {

    @Autowired
    private GameStateRepository gameStateRepository;

    // Vérifie si l'utilisateur est connecté
    private boolean isAuthenticated(HttpSession session) {
        return session.getAttribute("player") != null;
    }

    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        if (!isAuthenticated(session)) return "redirect:/login";
        
        Player player = (Player) session.getAttribute("player");
        model.addAttribute("username", player.getUsername());
        
        // Vérifier s'il y a une partie sauvegardée en cours
        Optional<GameState> savedGame = gameStateRepository.findFirstByPlayerAndCompletedFalseOrderBySavedAtDesc(player);
        model.addAttribute("hasSavedGame", savedGame.isPresent());
        
        return "index";
    }

    @GetMapping("/game")
    public String playGame(@RequestParam(required = false, defaultValue = "4x4") String difficulty,
                           @RequestParam(required = false, defaultValue = "false") boolean resume,
                           HttpSession session, Model model) {
        if (!isAuthenticated(session)) return "redirect:/login";
        
        Player player = (Player) session.getAttribute("player");
        
        if (resume) {
            Optional<GameState> savedGame = gameStateRepository.findFirstByPlayerAndCompletedFalseOrderBySavedAtDesc(player);
            if (savedGame.isPresent()) {
                model.addAttribute("gameState", savedGame.get());
                return "game";
            }
        }
        
        // Nouvelle partie
        model.addAttribute("difficulty", difficulty);
        return "game";
    }

    @PostMapping("/api/save")
    @ResponseBody
    public ResponseEntity<?> saveGame(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!isAuthenticated(session)) return ResponseEntity.status(401).build();
        
        Player player = (Player) session.getAttribute("player");
        String difficulty = (String) payload.get("difficulty");
        String boardData = (String) payload.get("boardData");
        int attempts = Integer.parseInt(payload.get("attempts").toString());
        int timeElapsed = Integer.parseInt(payload.get("timeElapsedSeconds").toString());
        boolean completed = (Boolean) payload.get("completed");
        
        // On calcule un score simple basé sur les tentatives et le temps (plus il est élevé, mieux c'est)
        // La difficulté ajoute un multiplicateur
        int multiplier = difficulty.equals("8x8") ? 3 : difficulty.equals("6x6") ? 2 : 1;
        int baseScore = 10000 * multiplier;
        int penalty = (attempts * 10) + (timeElapsed * 5);
        int score = Math.max(0, baseScore - penalty);

        GameState state = new GameState();
        state.setPlayer(player);
        state.setDifficulty(difficulty);
        state.setBoardData(boardData);
        state.setAttempts(attempts);
        setTimeElapsed(state, timeElapsed);
        state.setCompleted(completed);
        state.setScore(score);

        // Si on reprend une partie on devrait idéalement mettre à jour l'ancienne,
        // mais pour simplifier on crée une nouvelle sauvegarde
        gameStateRepository.save(state);

        return ResponseEntity.ok().body("{\"status\": \"success\"}");
    }

    private void setTimeElapsed(GameState state, int timeElapsed) {
        state.setTimeElapsedSeconds(timeElapsed);
    }

    @GetMapping("/leaderboard")
    public String leaderboard(HttpSession session, Model model) {
        if (!isAuthenticated(session)) return "redirect:/login";
        
        List<GameState> topGames = gameStateRepository.findTop10ByCompletedTrueOrderByScoreDesc();
        model.addAttribute("topGames", topGames);
        return "leaderboard";
    }
}

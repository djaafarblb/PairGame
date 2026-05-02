package com.univ.pairgame.repository;

import com.univ.pairgame.model.GameState;
import com.univ.pairgame.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Dépôt de données pour l'entité GameState.
 */
@Repository
public interface GameStateRepository extends JpaRepository<GameState, Long> {
    
    // Pour charger la dernière partie non terminée du joueur
    Optional<GameState> findFirstByPlayerAndCompletedFalseOrderBySavedAtDesc(Player player);
    
    // Pour afficher le leaderboard : parties terminées triées par score décroissant
    List<GameState> findTop10ByCompletedTrueOrderByScoreDesc();
}

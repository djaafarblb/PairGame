package com.univ.pairgame.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entité représentant l'état d'une partie (pour la sauvegarde et le leaderboard).
 */
@Entity
public class GameState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    private String difficulty; // ex: "4x4", "6x6", "8x8"
    
    @Lob 
    @Column(columnDefinition = "TEXT")
    private String boardData; // JSON représentant l'état des cartes
    
    private int attempts;
    private int timeElapsedSeconds;
    private boolean completed;
    
    private int score; // Score calculé pour le leaderboard
    
    private LocalDateTime savedAt;

    @PrePersist
    @PreUpdate
    public void updateTimestamp() {
        this.savedAt = LocalDateTime.now();
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
    
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    
    public String getBoardData() { return boardData; }
    public void setBoardData(String boardData) { this.boardData = boardData; }
    
    public int getAttempts() { return attempts; }
    public void setAttempts(int attempts) { this.attempts = attempts; }
    
    public int getTimeElapsedSeconds() { return timeElapsedSeconds; }
    public void setTimeElapsedSeconds(int timeElapsedSeconds) { this.timeElapsedSeconds = timeElapsedSeconds; }
    
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    
    public LocalDateTime getSavedAt() { return savedAt; }
    public void setSavedAt(LocalDateTime savedAt) { this.savedAt = savedAt; }
}

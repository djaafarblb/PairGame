package com.univ.pairgame.model;

import jakarta.persistence.*;
import java.util.List;

/**
 * Entité représentant un joueur du jeu Memory Match.
 */
@Entity
public class Player {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String username;
    
    @Column(nullable = false)
    private String password; // Note: À hasher dans un environnement de production
    
    @OneToMany(mappedBy = "player", cascade = CascadeType.ALL)
    private List<GameState> games;

    public Player() {}

    public Player(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public List<GameState> getGames() { return games; }
    public void setGames(List<GameState> games) { this.games = games; }
}

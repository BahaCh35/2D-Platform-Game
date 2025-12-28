package com.baha.db;

import com.baha.db.models.GameState;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class GameDAO {
    public static GameState loadGameState() {
        try (Connection conn = DatabaseManager.getConnection()) {
            String sql = "SELECT current_level, total_game_time, total_fire_gems_collected, total_water_gems_collected, total_fire_gems_possible, total_water_gems_possible, game_won FROM game_state WHERE id = 1";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        GameState state = new GameState();
                        state.currentLevel = rs.getInt(1);
                        state.totalGameTime = rs.getDouble(2);
                        state.totalFireGemsCollected = rs.getInt(3);
                        state.totalWaterGemsCollected = rs.getInt(4);
                        state.totalFireGemsPossible = rs.getInt(5);
                        state.totalWaterGemsPossible = rs.getInt(6);
                        state.gameWon = rs.getBoolean(7);
                        return state;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading game_state: " + e.getMessage());
        }
        return null;
    }

    public static void saveGameState(GameState state) {
        try (Connection conn = DatabaseManager.getConnection()) {
            String sql = "INSERT INTO game_state (id, current_level, total_game_time, total_fire_gems_collected, total_water_gems_collected, total_fire_gems_possible, total_water_gems_possible, game_won) "
                    + "VALUES (1,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE current_level = VALUES(current_level), total_game_time = VALUES(total_game_time), total_fire_gems_collected = VALUES(total_fire_gems_collected), total_water_gems_collected = VALUES(total_water_gems_collected), total_fire_gems_possible = VALUES(total_fire_gems_possible), total_water_gems_possible = VALUES(total_water_gems_possible), game_won = VALUES(game_won)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, state.currentLevel);
                ps.setDouble(2, state.totalGameTime);
                ps.setInt(3, state.totalFireGemsCollected);
                ps.setInt(4, state.totalWaterGemsCollected);
                ps.setInt(5, state.totalFireGemsPossible);
                ps.setInt(6, state.totalWaterGemsPossible);
                ps.setBoolean(7, state.gameWon);
                ps.executeUpdate();
            }
        } catch (Exception e) {
            System.err.println("Error saving game_state: " + e.getMessage());
        }
    }
}

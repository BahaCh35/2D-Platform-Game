package com.baha.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Data Access Object for managing best game scores.
 * Handles saving and retrieving the best completion time with player name.
 */
public class ScoreDAO {
    
    /**
     * Represents a best score record with player name and completion time.
     */
    public static class BestScore {
        public String playerName;
        public float completionTime;
        
        public BestScore(String playerName, float completionTime) {
            this.playerName = playerName;
            this.completionTime = completionTime;
        }
    }
    
    /**
     * Retrieves the best (fastest) completion time from the database.
     * Returns null if no score exists yet.
     */
    public static BestScore getBestScore() {
        System.out.println("[ScoreDAO] Attempting to retrieve best score from database...");
        String sql = "SELECT player_name, completion_time FROM best_scores ORDER BY completion_time ASC LIMIT 1";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            System.out.println("[ScoreDAO] Query executed successfully");
            
            if (rs.next()) {
                String playerName = rs.getString("player_name");
                float completionTime = rs.getFloat("completion_time");
                System.out.println("[ScoreDAO] Best score found: " + completionTime + "s by " + playerName);
                return new BestScore(playerName, completionTime);
            } else {
                System.out.println("[ScoreDAO] No best score found in database (table is empty)");
            }
            
        } catch (Exception e) {
            System.err.println("[ScoreDAO ERROR] Error retrieving best score: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Saves a new best score to the database.
     * Only saves if this time is better than the existing best.
     * 
     * @param playerName The name of the player who achieved this score
     * @param completionTime The time in seconds to complete all 5 levels
     * @return true if the score was saved as a new best, false otherwise
     */
    public static boolean saveBestScore(String playerName, float completionTime) {
        System.out.println("[ScoreDAO] Attempting to save score: " + playerName + " - " + completionTime + "s");
        
        // First check if this is actually a best score
        BestScore currentBest = getBestScore();
        if (currentBest != null && currentBest.completionTime <= completionTime) {
            System.out.println("[ScoreDAO] Not a new best score. Current best: " + currentBest.completionTime + "s");
            return false;
        }
        
        System.out.println("[ScoreDAO] This IS a new best score! Saving to database...");
        String sql = "INSERT INTO best_scores (player_name, completion_time, achieved_date) VALUES (?, ?, NOW())";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, playerName);
            stmt.setFloat(2, completionTime);
            
            System.out.println("[ScoreDAO] Executing INSERT statement...");
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("[ScoreDAO SUCCESS] New best score saved! " + playerName + ": " + completionTime + "s");
                return true;
            } else {
                System.err.println("[ScoreDAO WARNING] INSERT returned 0 rows affected");
            }
            
        } catch (Exception e) {
            System.err.println("[ScoreDAO ERROR] Error saving best score: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Checks if a given completion time would be a new best score.
     * 
     * @param completionTime The time to check
     * @return true if this would be a new best score, false otherwise
     */
    public static boolean isNewBestScore(float completionTime) {
        System.out.println("[ScoreDAO] Checking if " + completionTime + "s is a new best score...");
        BestScore currentBest = getBestScore();
        boolean isNew = currentBest == null || completionTime < currentBest.completionTime;
        System.out.println("[ScoreDAO] Is new best? " + isNew);
        return isNew;
    }
}

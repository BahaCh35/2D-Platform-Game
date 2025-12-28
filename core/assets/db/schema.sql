-- Schema for FireBoyAndWaterGirl best score tracking
-- Run these commands in your MySQL database (phpMyAdmin or mysql CLI)

CREATE DATABASE IF NOT EXISTS game_save;
USE game_save;

-- Best scores table: stores the fastest completion times with player names
CREATE TABLE IF NOT EXISTS best_scores (
  id INT AUTO_INCREMENT PRIMARY KEY,
  player_name VARCHAR(100) NOT NULL,
  completion_time FLOAT NOT NULL,
  achieved_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_completion_time (completion_time)
);

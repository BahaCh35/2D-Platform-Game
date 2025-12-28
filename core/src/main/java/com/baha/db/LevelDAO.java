package com.baha.db;

import com.baha.db.models.LevelData;
import com.baha.Platform;
import com.baha.Gem;
import com.baha.Door;
import com.baha.Hazard;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class LevelDAO {
    public static boolean levelExists(int levelNumber) {
        try (Connection conn = DatabaseManager.getConnection()) {
            String sql = "SELECT 1 FROM levels WHERE level_number = ? LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, levelNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (Exception e) {
            System.err.println("levelExists error: " + e.getMessage());
        }
        return false;
    }

    public static void saveLevel(LevelData level) {
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            // Ensure level row
            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO levels (level_number) VALUES (?) ON DUPLICATE KEY UPDATE level_number = level_number")) {
                ps.setInt(1, level.levelNumber);
                ps.executeUpdate();
            }

            // Delete existing entries for this level
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM platforms WHERE level_number = ?")) { ps.setInt(1, level.levelNumber); ps.executeUpdate(); }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM gems WHERE level_number = ?")) { ps.setInt(1, level.levelNumber); ps.executeUpdate(); }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM doors WHERE level_number = ?")) { ps.setInt(1, level.levelNumber); ps.executeUpdate(); }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM hazards WHERE level_number = ?")) { ps.setInt(1, level.levelNumber); ps.executeUpdate(); }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM players WHERE level_number = ?")) { ps.setInt(1, level.levelNumber); ps.executeUpdate(); }

            // Insert platforms
            String pSql = "INSERT INTO platforms (level_number, x, y, width, height) VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(pSql)) {
                for (Platform p : level.platforms) {
                    ps.setInt(1, level.levelNumber);
                    ps.setDouble(2, p.x);
                    ps.setDouble(3, p.y);
                    ps.setDouble(4, p.width);
                    ps.setDouble(5, p.height);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // Insert gems
            String gSql = "INSERT INTO gems (level_number, x, y, is_fire_gem, collected) VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(gSql)) {
                for (Gem g : level.gems) {
                    ps.setInt(1, level.levelNumber);
                    ps.setDouble(2, g.x);
                    ps.setDouble(3, g.y);
                    ps.setBoolean(4, g.isFireGem);
                    ps.setBoolean(5, g.collected);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // Insert doors
            String dSql = "INSERT INTO doors (level_number, x, y, is_fire_door, is_open) VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(dSql)) {
                for (Door d : level.doors) {
                    ps.setInt(1, level.levelNumber);
                    ps.setDouble(2, d.x);
                    ps.setDouble(3, d.y);
                    ps.setBoolean(4, d.isFireDoor);
                    ps.setBoolean(5, d.isOpen);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // Insert hazards
            String hSql = "INSERT INTO hazards (level_number, x, y, width, height, is_lava) VALUES (?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(hSql)) {
                for (Hazard h : level.hazards) {
                    ps.setInt(1, level.levelNumber);
                    ps.setDouble(2, h.x);
                    ps.setDouble(3, h.y);
                    ps.setDouble(4, h.width);
                    ps.setDouble(5, h.height);
                    ps.setBoolean(6, h.isLava);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // Insert player positions for the level
            String plSql = "INSERT INTO players (level_number, player_type, x, y, velocity_x, velocity_y, on_ground) VALUES (?,?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(plSql)) {
                // Fire boy
                ps.setInt(1, level.levelNumber);
                ps.setString(2, "fire");
                ps.setDouble(3, level.fireBoyX);
                ps.setDouble(4, level.fireBoyY);
                ps.setDouble(5, 0);
                ps.setDouble(6, 0);
                ps.setBoolean(7, true);
                ps.addBatch();
                // Water girl
                ps.setInt(1, level.levelNumber);
                ps.setString(2, "water");
                ps.setDouble(3, level.waterGirlX);
                ps.setDouble(4, level.waterGirlY);
                ps.setDouble(5, 0);
                ps.setDouble(6, 0);
                ps.setBoolean(7, true);
                ps.addBatch();
                ps.executeBatch();
            }

            conn.commit();
            conn.setAutoCommit(true);
        } catch (Exception e) {
            System.err.println("Error saving level: " + e.getMessage());
        }
    }

    public static LevelData loadLevel(int levelNumber) {
        LevelData level = new LevelData();
        level.levelNumber = levelNumber;
        try (Connection conn = DatabaseManager.getConnection()) {
            // Platforms
            try (PreparedStatement ps = conn.prepareStatement("SELECT x,y,width,height FROM platforms WHERE level_number = ?")) {
                ps.setInt(1, levelNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        level.platforms.add(new Platform((float)rs.getDouble(1), (float)rs.getDouble(2), (float)rs.getDouble(3), (float)rs.getDouble(4)));
                    }
                }
            }

            // Gems
            try (PreparedStatement ps = conn.prepareStatement("SELECT x,y,is_fire_gem,collected FROM gems WHERE level_number = ?")) {
                ps.setInt(1, levelNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Gem g = new Gem((float)rs.getDouble(1), (float)rs.getDouble(2), rs.getBoolean(3));
                        g.collected = rs.getBoolean(4);
                        level.gems.add(g);
                    }
                }
            }

            // Doors
            try (PreparedStatement ps = conn.prepareStatement("SELECT x,y,is_fire_door,is_open FROM doors WHERE level_number = ?")) {
                ps.setInt(1, levelNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Door d = new Door((float)rs.getDouble(1), (float)rs.getDouble(2), rs.getBoolean(3));
                        d.isOpen = rs.getBoolean(4);
                        level.doors.add(d);
                    }
                }
            }

            // Hazards
            try (PreparedStatement ps = conn.prepareStatement("SELECT x,y,width,height,is_lava FROM hazards WHERE level_number = ?")) {
                ps.setInt(1, levelNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        level.hazards.add(new Hazard((float)rs.getDouble(1), (float)rs.getDouble(2), (float)rs.getDouble(3), (float)rs.getDouble(4), rs.getBoolean(5)));
                    }
                }
            }

            // Players
            try (PreparedStatement ps = conn.prepareStatement("SELECT player_type, x, y FROM players WHERE level_number = ?")) {
                ps.setInt(1, levelNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String type = rs.getString(1);
                        if ("fire".equals(type)) {
                            level.fireBoyX = (float)rs.getDouble(2);
                            level.fireBoyY = (float)rs.getDouble(3);
                        } else if ("water".equals(type)) {
                            level.waterGirlX = (float)rs.getDouble(2);
                            level.waterGirlY = (float)rs.getDouble(3);
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error loading level: " + e.getMessage());
        }
        return level;
    }
}

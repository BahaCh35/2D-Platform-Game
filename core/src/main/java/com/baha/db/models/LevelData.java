package com.baha.db.models;

import java.util.ArrayList;
import com.baha.Platform;
import com.baha.Gem;
import com.baha.Door;
import com.baha.Hazard;

public class LevelData {
    public int levelNumber;
    public ArrayList<Platform> platforms = new ArrayList<>();
    public ArrayList<Gem> gems = new ArrayList<>();
    public ArrayList<Door> doors = new ArrayList<>();
    public ArrayList<Hazard> hazards = new ArrayList<>();
    // Player positions
    public float fireBoyX, fireBoyY, waterGirlX, waterGirlY;
}

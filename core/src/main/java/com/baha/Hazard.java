package com.baha;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Hazard {
    public float x, y;
    public float width, height;
    public boolean isLava; // true for lava (kills Water Girl), false for water (kills Fire Boy)

    public Hazard(float x, float y, float width, float height, boolean isLava) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.isLava = isLava;
    }

    public void draw(ShapeRenderer renderer) {
        if (isLava) {
            renderer.setColor(Color.ORANGE);
        } else {
            renderer.setColor(Color.CYAN);
        }
        renderer.rect(x, y, width, height);
    }

    public float getLeft() {
        return x;
    }

    public float getRight() {
        return x + width;
    }

    public float getBottom() {
        return y;
    }

    public float getTop() {
        return y + height;
    }

    public boolean overlaps(Player player) {
        return player.getRight() > getLeft() &&
               player.getLeft() < getRight() &&
               player.getTop() > getBottom() &&
               player.getBottom() < getTop();
    }

    public boolean killsPlayer(Player player) {
        if (!overlaps(player)) return false;
        // Lava kills Water Girl, Water kills Fire Boy
        return (isLava && !player.isFireBoy) || (!isLava && player.isFireBoy);
    }
}


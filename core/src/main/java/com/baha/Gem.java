package com.baha;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Gem {
    public float x, y;
    public float size = 20;
    public Color color; // Red for Fire Boy, Blue for Water Girl
    public boolean collected = false;
    public boolean isFireGem; // true for Fire Boy gem, false for Water Girl gem

    public Gem(float x, float y, boolean isFireGem) {
        this.x = x;
        this.y = y;
        this.isFireGem = isFireGem;
        this.color = isFireGem ? Color.RED : Color.BLUE;
    }

    public void draw(ShapeRenderer renderer) {
        if (!collected) {
            renderer.setColor(color);
            renderer.circle(x + size / 2, y + size / 2, size / 2);
        }
    }

    public float getLeft() {
        return x;
    }

    public float getRight() {
        return x + size;
    }

    public float getBottom() {
        return y;
    }

    public float getTop() {
        return y + size;
    }

    public boolean overlaps(Player player) {
        if (collected) return false;
        
        return player.getRight() > getLeft() &&
               player.getLeft() < getRight() &&
               player.getTop() > getBottom() &&
               player.getBottom() < getTop();
    }
}


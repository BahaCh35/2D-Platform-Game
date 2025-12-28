package com.baha;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Platform {
    public float x, y;
    public float width, height;
    public Color color;

    public Platform(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = new Color(0.5f, 0.5f, 0.5f, 1); // Gray color
    }

    public void draw(ShapeRenderer renderer) {
        renderer.setColor(color);
        renderer.rect(x, y, width, height);
    }

    // Collision detection helpers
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
}


package com.baha;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Door {
    public float x, y;
    public float width = 40;
    public float height = 60;
    public Color color; // Red for Fire Boy, Blue for Water Girl
    public boolean isOpen = false;
    public boolean isFireDoor; // true for Fire Boy door, false for Water Girl door

    public Door(float x, float y, boolean isFireDoor) {
        this.x = x;
        this.y = y;
        this.isFireDoor = isFireDoor;
        this.color = isFireDoor ? Color.RED : Color.BLUE;
    }

    public void draw(ShapeRenderer renderer) {
        if (isOpen) {
            renderer.setColor(color.r, color.g, color.b, 0.3f); // Transparent when open
        } else {
            renderer.setColor(color);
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
}


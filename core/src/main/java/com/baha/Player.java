package com.baha;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Player {
    public float x, y;
    public float width = 32;
    public float height = 32;
    public float speed = 200;
    public float jumpStrength = 500;
    public float velocityX = 0;
    public float velocityY = 0;
    public float gravity = -800;
    public boolean onGround = false;
    public Color color;
    public Texture texture;
    public boolean isFireBoy; // true for Fire Boy, false for Water Girl

    public Player(float x, float y, Color color, boolean isFireBoy) {
        this.x = x;
        this.y = y;
        this.color = color;
        this.isFireBoy = isFireBoy;
    }

    public void setTexture(Texture texture) {
        this.texture = texture;
    }

    public void update(float deltaTime) {
        // Apply gravity
        if (!onGround) {
            velocityY += gravity * deltaTime;
        }

        // Update position
        x += velocityX * deltaTime;
        y += velocityY * deltaTime;


        // Reset horizontal velocity (will be set by input)
        velocityX = 0;
    }

    public void jump() {
        if (onGround) {
            velocityY = jumpStrength;
            onGround = false;
        }
    }

    public void moveLeft(float deltaTime) {
        velocityX = -speed;
    }

    public void moveRight(float deltaTime) {
        velocityX = speed;
    }

    public void draw(SpriteBatch batch) {
        if (texture != null) {
            // Draw texture scaled to player size
            batch.draw(texture, x, y, width, height);
        }
        // Note: If texture is null, we'll draw using shapeRenderer in MainScreen
    }

    public void drawDebug(ShapeRenderer renderer) {
        renderer.setColor(color);
        renderer.rect(x, y, width, height);
    }

    // Get bounding box for collision detection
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
}


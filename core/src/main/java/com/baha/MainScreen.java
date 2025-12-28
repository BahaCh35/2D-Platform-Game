package com.baha;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.baha.db.ScoreDAO;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class MainScreen implements Screen {

    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private OrthographicCamera uiCamera;
    private Viewport viewport;
    private Viewport uiViewport;
    private BitmapFont font;
    private Music backgroundMusic;

    private Player fireBoy;
    private Player waterGirl;

    private Array<Platform> platforms;
    private Array<Door> doors;
    private Array<Gem> gems;
    private Array<Hazard> hazards;

    private int currentLevel = 1;
    private int fireGemsCollected = 0;
    private int waterGemsCollected = 0;
    private int totalFireGems = 0;
    private int totalWaterGems = 0;
    private boolean gameOver = false;
    private boolean levelComplete = false;
    private float gameOverTimer = 0;
    private float levelCompleteTimer = 0;
    
    // Total game statistics
    private float totalGameTime = 0;
    private int totalFireGemsCollectedAllLevels = 0;
    private int totalWaterGemsCollectedAllLevels = 0;
    private int totalFireGemsPossibleAllLevels = 0;
    private int totalWaterGemsPossibleAllLevels = 0;
    private boolean gameWon = false;
    
    // Best score tracking
    private ScoreDAO.BestScore bestScore = null;
    private boolean newBestScoreAchieved = false;

    // Jump input tracking to fix jump issues
    private boolean fireBoyJumpPressed = false;
    private boolean waterGirlJumpPressed = false;

    private static final float WORLD_WIDTH = 1200;
    private static final float WORLD_HEIGHT = 800;

    @Override
    public void show() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont(); // Default font
        
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        viewport.apply();
        camera.position.set(WORLD_WIDTH / 2, WORLD_HEIGHT / 2, 0);
        camera.update();

        uiCamera = new OrthographicCamera();
        uiViewport = new FitViewport(800, 600, uiCamera);
        uiViewport.apply();
        uiCamera.position.set(400, 300, 0);
        uiCamera.update();

        // Initialize players (using colored blocks, no textures needed)
        fireBoy = new Player(100, 200, Color.RED, true);
        waterGirl = new Player(150, 200, Color.BLUE, false);

        // Initialize game objects
        platforms = new Array<>();
        doors = new Array<>();
        gems = new Array<>();
        hazards = new Array<>();

        // Load and play background music (optional - game works without it)
        try {
        	backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("soundtrack.mp3"));
                if (backgroundMusic != null) {
                    backgroundMusic.setLooping(true);
                    backgroundMusic.setVolume(0.5f); // 50% volume
                    backgroundMusic.play();
                }
            
        } catch (Exception e) {
            // Music file not found or couldn't load - game continues normally
            backgroundMusic = null;
        }
        
        // Load best score from database
        loadBestScore();

        createLevel();
    }

    
    private void createLevel() {
        // Reset gem counters for new level
        fireGemsCollected = 0;
        waterGemsCollected = 0;
        totalFireGems = 0;
        totalWaterGems = 0;
        gameOver = false;
        levelComplete = false;
        gameOverTimer = 0;
        levelCompleteTimer = 0;
        
        // Reset player positions
        fireBoy.x = 100;
        fireBoy.y = 200;
        waterGirl.x = 150;
        waterGirl.y = 200;
        fireBoy.velocityX = 0;
        fireBoy.velocityY = 0;
        waterGirl.velocityX = 0;
        waterGirl.velocityY = 0;
        
        // Reset jump input states
        fireBoyJumpPressed = false;
        waterGirlJumpPressed = false;
        
        // Clear existing objects
        platforms.clear();
        doors.clear();
        gems.clear();
        hazards.clear();
        
        // Ground platform
        platforms.add(new Platform(0, 0, WORLD_WIDTH, 50));
        
        // Create level based on currentLevel (1-5)
        switch (currentLevel) {
            case 1:
                createLevel1();
                break;
            case 2:
                createLevel2();
                break;
            case 3:
                createLevel3();
                break;
            case 4:
                createLevel4();
                break;
            case 5:
                createLevel5();
                break;
        }
        
        // Count total gems for this level
        for (Gem gem : gems) {
            if (gem.isFireGem) {
                totalFireGems++;
                totalFireGemsPossibleAllLevels++;
            } else {
                totalWaterGems++;
                totalWaterGemsPossibleAllLevels++;
            }
        }
    }
    
    private void createLevel1() {
        // Level 1 - Easy: Simple platforms, few hazards
        platforms.add(new Platform(600, 350, 200, 20));
        platforms.add(new Platform(600, 250, 200, 20));
        platforms.add(new Platform(400, 350, 200, 20));
        
        doors.add(new Door(1100, 50, true));
        doors.add(new Door(1150, 50, false));
        
        gems.add(new Gem(350, 200, true));
        gems.add(new Gem(650, 300, false));
        gems.add(new Gem(700, 300, true));
        
        hazards.add(new Hazard(400, 50, 100, 50, true));
        hazards.add(new Hazard(700, 50, 100, 50, false));
    }
    
    private void createLevel2() {
        // Level 2 - Medium: More platforms, more gems, more hazards
        platforms.add(new Platform(250, 150, 150, 20));
        platforms.add(new Platform(500, 200, 150, 20));
        platforms.add(new Platform(750, 250, 150, 20));
        platforms.add(new Platform(350, 350, 200, 20));
        platforms.add(new Platform(600, 400, 150, 20));
        
        doors.add(new Door(1100, 50, true));
        doors.add(new Door(1150, 50, false));
        
        gems.add(new Gem(300, 200, true));
        gems.add(new Gem(550, 250, false));
        gems.add(new Gem(800, 300, true));
        gems.add(new Gem(400, 400, false));
        gems.add(new Gem(650, 450, true));
        
        hazards.add(new Hazard(300, 50, 100, 50, true));
        hazards.add(new Hazard(600, 50, 100, 50, false));
        hazards.add(new Hazard(900, 50, 100, 50, true));
    }
    
    private void createLevel3() {
        // Level 3 - Hard: Complex platforming, many hazards
        platforms.add(new Platform(200, 150, 120, 20));
        platforms.add(new Platform(400, 200, 120, 20));
        platforms.add(new Platform(600, 150, 120, 20));
        platforms.add(new Platform(800, 250, 120, 20));
        platforms.add(new Platform(300, 350, 150, 20));
        platforms.add(new Platform(550, 400, 150, 20));
        platforms.add(new Platform(750, 450, 120, 20));
        platforms.add(new Platform(450, 550, 150, 20));
        
        doors.add(new Door(1100, 50, true));
        doors.add(new Door(1150, 50, false));
        
        gems.add(new Gem(250, 200, true));
        gems.add(new Gem(450, 250, false));
        gems.add(new Gem(650, 200, true));
        gems.add(new Gem(850, 300, false));
        gems.add(new Gem(350, 400, true));
        gems.add(new Gem(600, 450, false));
        gems.add(new Gem(800, 500, true));
        gems.add(new Gem(500, 600, false));
        
        hazards.add(new Hazard(250, 50, 80, 50, true));
        hazards.add(new Hazard(450, 50, 80, 50, false));
        hazards.add(new Hazard(650, 50, 80, 50, true));
        hazards.add(new Hazard(850, 50, 80, 50, false));
        hazards.add(new Hazard(350, 200, 80, 50, true));
    }
    
    private void createLevel4() {
        // Level 4 - Very Hard: Precise jumps, many obstacles
        platforms.add(new Platform(150, 120, 100, 20));
        platforms.add(new Platform(350, 180, 100, 20));
        platforms.add(new Platform(550, 120, 100, 20));
        platforms.add(new Platform(750, 200, 100, 20));
        platforms.add(new Platform(950, 150, 100, 20));
        platforms.add(new Platform(200, 300, 120, 20));
        platforms.add(new Platform(450, 350, 120, 20));
        platforms.add(new Platform(700, 400, 120, 20));
        platforms.add(new Platform(300, 500, 150, 20));
        platforms.add(new Platform(600, 550, 150, 20));
        platforms.add(new Platform(850, 600, 120, 20));
        
        doors.add(new Door(1100, 50, true));
        doors.add(new Door(1150, 50, false));
        
        gems.add(new Gem(200, 170, true));
        gems.add(new Gem(400, 230, false));
        gems.add(new Gem(600, 170, true));
        gems.add(new Gem(800, 250, false));
        gems.add(new Gem(1000, 200, true));
        gems.add(new Gem(250, 350, false));
        gems.add(new Gem(500, 400, true));
        gems.add(new Gem(750, 450, false));
        gems.add(new Gem(350, 550, true));
        gems.add(new Gem(650, 600, false));
        
        hazards.add(new Hazard(200, 50, 70, 50, true));
        hazards.add(new Hazard(400, 50, 70, 50, false));
        hazards.add(new Hazard(600, 50, 70, 50, true));
        hazards.add(new Hazard(800, 50, 70, 50, false));
        hazards.add(new Hazard(1000, 50, 70, 50, true));
        hazards.add(new Hazard(300, 200, 70, 50, false));
        hazards.add(new Hazard(500, 250, 70, 50, true));
    }
    
    private void createLevel5() {
        // Level 5 - Extreme: Maximum difficulty
        platforms.add(new Platform(100, 100, 80, 20));
        platforms.add(new Platform(250, 150, 80, 20));
        platforms.add(new Platform(400, 100, 80, 20));
        platforms.add(new Platform(550, 180, 80, 20));
        platforms.add(new Platform(700, 120, 80, 20));
        platforms.add(new Platform(850, 200, 80, 20));
        platforms.add(new Platform(1000, 150, 80, 20));
        platforms.add(new Platform(150, 280, 100, 20));
        platforms.add(new Platform(350, 320, 100, 20));
        platforms.add(new Platform(550, 280, 100, 20));
        platforms.add(new Platform(750, 350, 100, 20));
        platforms.add(new Platform(200, 450, 120, 20));
        platforms.add(new Platform(450, 480, 120, 20));
        platforms.add(new Platform(700, 520, 120, 20));
        platforms.add(new Platform(300, 600, 150, 20));
        platforms.add(new Platform(600, 650, 150, 20));
        
        doors.add(new Door(1100, 50, true));
        doors.add(new Door(1150, 50, false));
        
        gems.add(new Gem(140, 150, true));
        gems.add(new Gem(290, 200, false));
        gems.add(new Gem(440, 150, true));
        gems.add(new Gem(590, 230, false));
        gems.add(new Gem(740, 170, true));
        gems.add(new Gem(890, 250, false));
        gems.add(new Gem(1040, 200, true));
        gems.add(new Gem(190, 330, false));
        gems.add(new Gem(390, 370, true));
        gems.add(new Gem(590, 330, false));
        gems.add(new Gem(790, 400, true));
        gems.add(new Gem(240, 500, false));
        gems.add(new Gem(490, 530, true));
        gems.add(new Gem(740, 570, false));
        gems.add(new Gem(350, 650, true));
        
        hazards.add(new Hazard(150, 50, 60, 50, true));
        hazards.add(new Hazard(300, 50, 60, 50, false));
        hazards.add(new Hazard(450, 50, 60, 50, true));
        hazards.add(new Hazard(600, 50, 60, 50, false));
        hazards.add(new Hazard(750, 50, 60, 50, true));
        hazards.add(new Hazard(900, 50, 60, 50, false));
        hazards.add(new Hazard(1050, 50, 60, 50, true));
        hazards.add(new Hazard(200, 150, 60, 50, false));
        hazards.add(new Hazard(500, 200, 60, 50, true));
        hazards.add(new Hazard(800, 250, 60, 50, false));
        hazards.add(new Hazard(250, 350, 60, 50, true));
        hazards.add(new Hazard(550, 380, 60, 50, false));
    }
    

    @Override
    public void render(float delta) {
        if (gameOver) {
            gameOverTimer += delta;
            if (gameOverTimer > 2.0f) {
                resetLevel();
            }
            // Ensure game is paused if gameOver
            return; // Stop rendering and updating game if game over
        }

        if (levelComplete) {
            levelCompleteTimer += delta;
            if (levelCompleteTimer > 1.0f) { // After 1 second delay
                // Add gems from completed level to total
                totalFireGemsCollectedAllLevels += fireGemsCollected;
                totalWaterGemsCollectedAllLevels += waterGemsCollected;
                
                if (currentLevel < 5) {
                    currentLevel++;
                    System.out.println("Now starting Level " + currentLevel);
                    createLevel(); // This will reset player positions and create the new level
                } else {
                    // Game complete - all 5 levels finished!
                    gameWon = true;
                    System.out.println("ALL LEVELS COMPLETE! Total time: " + totalGameTime + "s");
                    System.out.println("Fire gems: " + totalFireGemsCollectedAllLevels + "/" + totalFireGemsPossibleAllLevels);
                    System.out.println("Water Gems: " + totalWaterGemsCollectedAllLevels + "/" + totalWaterGemsPossibleAllLevels);
                    
                    // Check if this is a new best score
                    checkAndSaveBestScore();
                }
                // Crucially, reset levelComplete flag *after* advancement logic
                levelComplete = false; // Reset to allow normal gameplay
            }
            // Ensure game is paused if levelComplete (during the 1 second delay)
            return; // Stop rendering and updating game if level complete (during delay)
        }
        
        // Update total game time (only when playing, not when game over or level complete)
        if (!gameOver && !levelComplete && !gameWon) {
            totalGameTime += delta;
        }

        ScreenUtils.clear(0.1f, 0.1f, 0.2f, 1); // Dark blue background

        if (!gameWon) {
            handleInput(delta);
            update(delta);
            checkCollisions();
            checkGameState();
        } else {
            handleInput(delta); // Still allow R key to restart
        }

        // Update camera to follow players (center between them)
        float avgX = (fireBoy.x + waterGirl.x) / 2;
        float avgY = (fireBoy.y + waterGirl.y) / 2;
        // Follow players directly to ensure they're always visible
        camera.position.x = avgX;
        camera.position.y = avgY;
        camera.update();

        // Set viewport matrices
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        // Draw everything
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Draw platforms
        for (Platform platform : platforms) {
            platform.draw(shapeRenderer);
        }

        // Draw hazards
        for (Hazard hazard : hazards) {
            hazard.draw(shapeRenderer);
        }

        // Draw doors
        for (Door door : doors) {
            door.draw(shapeRenderer);
        }

        // Draw gems
        for (Gem gem : gems) {
            gem.draw(shapeRenderer);
        }

        shapeRenderer.end();

        // Draw players as colored blocks (no textures)
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        fireBoy.drawDebug(shapeRenderer);
        waterGirl.drawDebug(shapeRenderer);
        shapeRenderer.end();

        // Draw UI (using UI camera)
        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();
        drawUI();
        batch.end();
    }

    private void drawUI() {
        GlyphLayout layout = new GlyphLayout();
        
        // Draw level and gem counters
        font.setColor(Color.WHITE);
        font.getData().setScale(2.0f);
        font.draw(batch, "Level " + currentLevel + " / 5", 20, 580);
        font.getData().setScale(1.5f);
        font.draw(batch, "Fire gems: " + fireGemsCollected + "/" + totalFireGems, 20, 550);
        font.draw(batch, "Water Gems: " + waterGemsCollected + "/" + totalWaterGems, 20, 520);
        
        // Draw best score in top-right corner
        if (bestScore != null) {
            font.setColor(Color.GOLD);
            font.getData().setScale(1.3f);
            String bestScoreText = "Current Best Record: " + String.format("%.1f", bestScore.completionTime) + "s by " + bestScore.playerName;
            layout.setText(font, bestScoreText);
            font.draw(batch, bestScoreText, 800 - layout.width - 20, 580);
        }
        
        // Draw game over message
        if (gameOver) {
            font.setColor(Color.RED);
            font.getData().setScale(2.5f);
            String message = "GAME OVER!";
            layout.setText(font, message);
            font.draw(batch, message, (800 - layout.width) / 2, 400);
            
            font.setColor(Color.WHITE);
            font.getData().setScale(1.2f);
            String resetMsg = "Resetting in " + (int)(2.0f - gameOverTimer) + "...";
            layout.setText(font, resetMsg);
            font.draw(batch, resetMsg, (800 - layout.width) / 2, 350);
        }
        
        // Draw level complete message
        if (levelComplete && !gameWon) {
            font.setColor(Color.GREEN);
            font.getData().setScale(2.5f);
            String message = "LEVEL " + currentLevel + " COMPLETE!";
            layout.setText(font, message);
            font.draw(batch, message, (800 - layout.width) / 2, 400);
            
            if (currentLevel < 5) {
                font.setColor(Color.WHITE);
                font.getData().setScale(1.2f);
                String nextMsg = "Starting Level " + (currentLevel + 1) + "...";
                layout.setText(font, nextMsg);
                font.draw(batch, nextMsg, (800 - layout.width) / 2, 350);
            }
        }
        
        // Draw victory screen with statistics
        if (gameWon) {
            font.setColor(Color.YELLOW);
            font.getData().setScale(3.0f);
            String winMsg = "YOU WIN!";
            layout.setText(font, winMsg);
            font.draw(batch, winMsg, (800 - layout.width) / 2, 500);
            
            font.setColor(Color.WHITE);
            font.getData().setScale(2.0f);
            String timeMsg = "Total Time: " + String.format("%.1f", totalGameTime) + " seconds";
            layout.setText(font, timeMsg);
            font.draw(batch, timeMsg, (800 - layout.width) / 2, 450);
            
            font.setColor(Color.RED);
            font.getData().setScale(1.8f);
            String fireGemsMsg = "Fire gems: " + totalFireGemsCollectedAllLevels + " / " + totalFireGemsPossibleAllLevels;
            layout.setText(font, fireGemsMsg);
            font.draw(batch, fireGemsMsg, (800 - layout.width) / 2, 400);
            
            font.setColor(Color.CYAN);
            font.getData().setScale(1.8f);
            String waterGemsMsg = "Water Gems: " + totalWaterGemsCollectedAllLevels + " / " + totalWaterGemsPossibleAllLevels;
            layout.setText(font, waterGemsMsg);
            font.draw(batch, waterGemsMsg, (800 - layout.width) / 2, 360);
            
            font.setColor(Color.LIGHT_GRAY);
            font.getData().setScale(1.2f);
            String restartMsg = "Press R to restart from Level 1";
            layout.setText(font, restartMsg);
            font.draw(batch, restartMsg, (800 - layout.width) / 2, 300);
        }
        
        // Controls hint removed
        
        font.getData().setScale(1.0f); // Reset scale
    }

    private void resetLevel() {
        // Reset player positions
        fireBoy.x = 100;
        fireBoy.y = 200;
        waterGirl.x = 150;
        waterGirl.y = 200;
        fireBoy.velocityX = 0;
        fireBoy.velocityY = 0;
        waterGirl.velocityX = 0;
        waterGirl.velocityY = 0;
        
        // Reset jump input states
        fireBoyJumpPressed = false;
        waterGirlJumpPressed = false;
        
        // Reset gems
        for (Gem gem : gems) {
            gem.collected = false;
        }
        
        // Reset doors
        for (Door door : doors) {
            door.isOpen = false;
        }
        
        // Reset game state
        fireGemsCollected = 0;
        waterGemsCollected = 0;
        gameOver = false;
        levelComplete = false;
        gameOverTimer = 0;
        levelCompleteTimer = 0;
    }

    private void handleInput(float delta) {
        // Reset/restart key
        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.R)) {
            currentLevel = 1; // Reset to level 1
            totalGameTime = 0; // Reset total time
            totalFireGemsCollectedAllLevels = 0; // Reset Fire gems
            totalWaterGemsCollectedAllLevels = 0; // Reset water gems
            totalFireGemsPossibleAllLevels = 0; // Reset possible Fire gems
            totalWaterGemsPossibleAllLevels = 0; // Reset possible water gems
            gameWon = false; // Reset win state
            createLevel(); // Recreate the level
        }
        
        if (gameOver || levelComplete) {
            return; // Don't process movement when game is over/complete
        }
        
        // Fire Boy controls (Arrow keys) - Fixed jump input
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.LEFT)) {
            fireBoy.moveLeft(delta);
        }
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.RIGHT)) {
            fireBoy.moveRight(delta);
        }
        // Check for jump input - use both isKeyJustPressed and continuous check
        boolean upPressed = Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.UP);
        if (upPressed && !fireBoyJumpPressed && fireBoy.onGround) {
            fireBoy.jump();
        }
        fireBoyJumpPressed = upPressed;

        // Water Girl controls (WASD) - Fixed jump input
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.A)) {
            waterGirl.moveLeft(delta);
        }
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.D)) {
            waterGirl.moveRight(delta);
        }
        // Check for jump input - use both isKeyJustPressed and continuous check
        boolean wPressed = Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.W);
        if (wPressed && !waterGirlJumpPressed && waterGirl.onGround) {
            waterGirl.jump();
        }
        waterGirlJumpPressed = wPressed;
    }

    private void update(float delta) {
        fireBoy.update(delta);
        waterGirl.update(delta);
    }

    private void checkCollisions() {
        // Check platform collisions for Fire Boy
        fireBoy.onGround = false;
        for (Platform platform : platforms) {
            if (platform.overlaps(fireBoy)) {
                // Calculate overlap amounts
                float overlapLeft = fireBoy.getRight() - platform.getLeft();
                float overlapRight = platform.getRight() - fireBoy.getLeft();
                float overlapTop = fireBoy.getTop() - platform.getBottom();
                float overlapBottom = platform.getTop() - fireBoy.getBottom();
                
                // Find minimum overlap to determine collision side
                float minOverlap = Math.min(Math.min(overlapLeft, overlapRight), 
                                           Math.min(overlapTop, overlapBottom));
                
                // Handle top collision (landing on platform)
                if (minOverlap == overlapBottom && fireBoy.velocityY <= 0) {
                    fireBoy.y = platform.getTop();
                    fireBoy.velocityY = 0;
                    fireBoy.onGround = true;
                }
                // Handle left collision
                else if (minOverlap == overlapLeft) {
                    fireBoy.x = platform.getLeft() - fireBoy.width;
                    fireBoy.velocityX = 0;
                }
                // Handle right collision
                else if (minOverlap == overlapRight) {
                    fireBoy.x = platform.getRight();
                    fireBoy.velocityX = 0;
                }
                // Handle bottom collision (hitting platform from below)
                else if (minOverlap == overlapTop && fireBoy.velocityY > 0) {
                    fireBoy.y = platform.getBottom() - fireBoy.height;
                    fireBoy.velocityY = 0;
                }
            }
        }

        // Check platform collisions for Water Girl
        waterGirl.onGround = false;
        for (Platform platform : platforms) {
            if (platform.overlaps(waterGirl)) {
                float overlapLeft = waterGirl.getRight() - platform.getLeft();
                float overlapRight = platform.getRight() - waterGirl.getLeft();
                float overlapTop = waterGirl.getTop() - platform.getBottom();
                float overlapBottom = platform.getTop() - waterGirl.getBottom();
                
                float minOverlap = Math.min(Math.min(overlapLeft, overlapRight), 
                                           Math.min(overlapTop, overlapBottom));
                
                if (minOverlap == overlapBottom && waterGirl.velocityY <= 0) {
                    waterGirl.y = platform.getTop();
                    waterGirl.velocityY = 0;
                    waterGirl.onGround = true;
                }
                else if (minOverlap == overlapLeft) {
                    waterGirl.x = platform.getLeft() - waterGirl.width;
                    waterGirl.velocityX = 0;
                }
                else if (minOverlap == overlapRight) {
                    waterGirl.x = platform.getRight();
                    waterGirl.velocityX = 0;
                }
                else if (minOverlap == overlapTop && waterGirl.velocityY > 0) {
                    waterGirl.y = platform.getBottom() - waterGirl.height;
                    waterGirl.velocityY = 0;
                }
            }
        }

        // Check if either player falls below the ground platform - CHECK HERE EVERY FRAME
        float fallThreshold = 30; // If player's bottom falls below y=30, game over
        if (fireBoy.y < fallThreshold || waterGirl.y < fallThreshold) {
            if (!gameOver) {
                System.out.println("Player fell! FireBoy y=" + fireBoy.y + ", WaterGirl y=" + waterGirl.y);
                gameOver = true;
                gameOverTimer = 0;
            }
        }
        
        // Check player-on-player collisions (Pico Park style stacking)
        boolean playersOverlapHorizontally = fireBoy.getRight() > waterGirl.getLeft() && 
                                             fireBoy.getLeft() < waterGirl.getRight();
        
        if (playersOverlapHorizontally) {
            // Fire Boy landing on Water Girl
            if (fireBoy.getBottom() <= waterGirl.getTop() + 5 && 
                fireBoy.getBottom() >= waterGirl.getTop() - 1 &&
                fireBoy.velocityY <= 0 &&
                fireBoy.getTop() > waterGirl.getTop()) {
                fireBoy.y = waterGirl.getTop();
                fireBoy.velocityY = 0;
                fireBoy.onGround = true;
            }
            // Water Girl landing on Fire Boy
            else if (waterGirl.getBottom() <= fireBoy.getTop() + 5 &&
                     waterGirl.getBottom() >= fireBoy.getTop() - 1 &&
                     waterGirl.velocityY <= 0 &&
                     waterGirl.getTop() > fireBoy.getTop()) {
                waterGirl.y = fireBoy.getTop();
                waterGirl.velocityY = 0;
                waterGirl.onGround = true;
            }
            // Maintain stacking - only if already stacked (very tight tolerance)
            else if (Math.abs(fireBoy.getBottom() - waterGirl.getTop()) <= 1 &&
                     fireBoy.getTop() > waterGirl.getTop() + 5) {
                fireBoy.y = waterGirl.getTop();
            }
            else if (Math.abs(waterGirl.getBottom() - fireBoy.getTop()) <= 1 &&
                     waterGirl.getTop() > fireBoy.getTop() + 5) {
                waterGirl.y = fireBoy.getTop();
            }
        }

        // Check gem collection
        for (Gem gem : gems) {
            if (gem.isFireGem && gem.overlaps(fireBoy)) {
                gem.collected = true;
                fireGemsCollected++;
            }
            if (!gem.isFireGem && gem.overlaps(waterGirl)) {
                gem.collected = true;
                waterGemsCollected++;
            }
        }

        // Doors are always open (no gem requirement)
        for (Door door : doors) {
            door.isOpen = true;
        }

        // Check hazards - FireBoy dies in water, WaterGirl dies in lava
        for (Hazard hazard : hazards) {
            if (hazard.killsPlayer(fireBoy)) {
                System.out.println("FireBoy hit hazard! isLava=" + hazard.isLava);
                if (!gameOver) {
                    gameOver = true;
                    gameOverTimer = 0;
                }
            }
            if (hazard.killsPlayer(waterGirl)) {
                System.out.println("WaterGirl hit hazard! isLava=" + hazard.isLava);
                if (!gameOver) {
                    gameOver = true;
                    gameOverTimer = 0;
                }
            }
        }
    }

    private void checkGameState() {
        // Fall detection is now in checkCollisions() - check here is removed
        
        boolean fireBoyAtDoor = false;
        boolean waterGirlAtDoor = false;

        for (Door door : doors) {
            if (door.isFireDoor && door.overlaps(fireBoy)) {
                fireBoyAtDoor = true;
            }
            if (!door.isFireDoor && door.overlaps(waterGirl)) {
                waterGirlAtDoor = true;
            }
        }

        if (fireBoyAtDoor && waterGirlAtDoor && !levelComplete) {
            System.out.println("BOTH PLAYERS AT DOORS! Level " + currentLevel + " complete! Advancing to next level...");
            levelComplete = true;
            levelCompleteTimer = 0;
        }
        
        // Debug output to help diagnose issues
        if (fireBoyAtDoor && !waterGirlAtDoor) {
            System.out.println("Fire Boy at door, waiting for Water Girl...");
        }
        if (waterGirlAtDoor && !fireBoyAtDoor) {
            System.out.println("Water Girl at door, waiting for Fire Boy...");
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        if (backgroundMusic != null) {
            backgroundMusic.dispose();
        }
    }
    
    /**
     * Loads the best score from the database on game start.
     */
    private void loadBestScore() {
        System.out.println("\n=== [MainScreen] Loading Best Score from Database ===");
        try {
            bestScore = ScoreDAO.getBestScore();
            if (bestScore != null) {
                System.out.println("[MainScreen] ✓ Best score loaded successfully: " + bestScore.completionTime + "s by " + bestScore.playerName);
            } else {
                System.out.println("[MainScreen] ℹ No best score found yet (this is normal for first run).");
            }
        } catch (Exception e) {
            System.err.println("[MainScreen ERROR] Failed to load best score: " + e.getMessage());
            e.printStackTrace();
            // Game continues normally even if DB is not available
        }
        System.out.println("=== [MainScreen] Best Score Loading Complete ===\n");
    }
    
    /**
     * Checks if the current completion time is a new best score.
     * If it is, prompts the player for their name and saves it to the database.
     */
    private void checkAndSaveBestScore() {
        System.out.println("\n=== [MainScreen] Checking for New Best Score ===");
        System.out.println("[MainScreen] Current completion time: " + totalGameTime + "s");
        
        try {
            // Check if this is a new best score
            if (ScoreDAO.isNewBestScore(totalGameTime)) {
                System.out.println("[MainScreen] 🏆 NEW BEST SCORE DETECTED! " + totalGameTime + "s");
                
                // Prompt player for their name (runs in background thread to avoid blocking)
                new Thread(() -> {
                        System.out.println("[MainScreen] Showing name input dialog...");
                        final String[] result = new String[1];
                        try {
                            SwingUtilities.invokeAndWait(() -> {
                                result[0] = JOptionPane.showInputDialog(
                                    null,
                                    "New Score of  " + String.format("%.1f", totalGameTime) + " seconds, Enter your name to save it:",
                                    "NEW BEST SCORE!",
                                    JOptionPane.PLAIN_MESSAGE
                                );
                            });
                        } catch (Exception e) {
                            System.err.println("[MainScreen ERROR] Failed to show input dialog: " + e.getMessage());
                            e.printStackTrace();
                        }

                        String playerName = result[0];
                        if (playerName != null && !playerName.trim().isEmpty()) {
                            playerName = playerName.trim();
                            if (playerName.length() > 100) {
                                playerName = playerName.substring(0, 100);
                            }

                            System.out.println("[MainScreen] Player entered name: '" + playerName + "'");
                            boolean saved = ScoreDAO.saveBestScore(playerName, totalGameTime);
                            if (saved) {
                                System.out.println("[MainScreen] ✓ Best score saved successfully!");
                                newBestScoreAchieved = true;
                                // Reload best score to update UI
                                loadBestScore();
                            } else {
                                System.err.println("[MainScreen WARNING] Score was not saved");
                            }
                        } else {
                            System.out.println("[MainScreen] Player cancelled name input, score not saved.");
                        }
                }).start();
            } else {
                System.out.println("[MainScreen] Not a new best score. Current best is better.");
            }
        } catch (Exception e) {
            System.err.println("[MainScreen ERROR] Error checking/saving best score: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("=== [MainScreen] Best Score Check Complete ===\n");
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        uiViewport.update(width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}

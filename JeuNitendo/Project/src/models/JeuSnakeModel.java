package models;

import java.util.Random;

public class JeuSnakeModel {
    private static final int TILE_SIZE = 25;
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int MAX_BODY_PARTS = (WIDTH * HEIGHT) / (TILE_SIZE * TILE_SIZE);
    private static final float HEAD_SIZE_MULTIPLIER = 1.4f;
    
    private final int[][] snakeBody;
    private int bodyParts;
    private int foodX;
    private int foodY;
    private char direction = 'R';
    private boolean running = false;
    private int score = 0;
    private int level = 1;
    private final Random random;
    
    public JeuSnakeModel() {
        snakeBody = new int[MAX_BODY_PARTS][2];
        random = new Random();
    }
    
    public void initGame() {
        bodyParts = 3;
        score = 0;
        level = 1;
        direction = 'R';
        running = false; 
        
        for (int i = 0; i < bodyParts; i++) {
            snakeBody[i][0] = WIDTH / 2 - i * TILE_SIZE;
            snakeBody[i][1] = HEIGHT / 2;
        }
        
        newFood();
    }
    
    public void newFood() {
        boolean validPosition;
        do {
            validPosition = true;
            foodX = random.nextInt(WIDTH / TILE_SIZE) * TILE_SIZE;
            foodY = random.nextInt(HEIGHT / TILE_SIZE) * TILE_SIZE;
            
            for (int i = 0; i < bodyParts; i++) {
                if (foodX == snakeBody[i][0] && foodY == snakeBody[i][1]) {
                    validPosition = false;
                    break;
                }
            }
        } while (!validPosition);
    }
    
    public int getWidth() { return WIDTH; }
    public int getHeight() { return HEIGHT; }
    public int[][] getSnakeBody() { return snakeBody; }
    public int getBodyParts() { return bodyParts; }
    public int getFoodX() { return foodX; }
    public int getFoodY() { return foodY; }
    public char getDirection() { return direction; }
    public boolean isRunning() { return running; }
    public int getScore() { return score; }
    public int getLevel() { return level; }
    public int getMaxBodyParts() { return MAX_BODY_PARTS; }
    
    public void setDirection(char direction) { this.direction = direction; }
    public void setRunning(boolean running) { this.running = running; }
    public void incrementBodyParts() { bodyParts++; }
    public void addScore(int points) { score += points; }
    public void incrementLevel() { level++; }
    public int getTileSize() { return TILE_SIZE; }
    public int getHeadSize() { 
        return Math.round(TILE_SIZE * HEAD_SIZE_MULTIPLIER); 
    }

    public int getRoundedHeadSize() { 
        return Math.round(getHeadSize()); 
    }
    
}
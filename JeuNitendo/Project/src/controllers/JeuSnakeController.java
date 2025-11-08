package controllers;

import models.JeuSnakeModel;
import java.awt.event.KeyEvent;

public class JeuSnakeController {
    private final JeuSnakeModel model;
    
    public JeuSnakeController(JeuSnakeModel model) {
        this.model = model;
    }
    
    public void update() {
        if (model.isRunning()) {
            move();
            checkFood();
            checkCollisions();
        }
    }
    
    private void move() {
        for (int i = model.getBodyParts(); i > 0; i--) {
            model.getSnakeBody()[i][0] = model.getSnakeBody()[i-1][0];
            model.getSnakeBody()[i][1] = model.getSnakeBody()[i-1][1];
        }
        
        switch (model.getDirection()) {
            case 'U' -> model.getSnakeBody()[0][1] -= model.getTileSize();
            case 'D' -> model.getSnakeBody()[0][1] += model.getTileSize();
            case 'L' -> model.getSnakeBody()[0][0] -= model.getTileSize();
            case 'R' -> model.getSnakeBody()[0][0] += model.getTileSize();
        }
    }
    
    private void checkFood() {
        if ((model.getSnakeBody()[0][0] == model.getFoodX()) && 
            (model.getSnakeBody()[0][1] == model.getFoodY())) {
            model.incrementBodyParts();
            model.addScore(10);
            
            if (model.getScore() % 50 == 0) {
                model.incrementLevel();
            }
            
            model.newFood();
        }
    }
    
    private void checkCollisions() {
        for (int i = model.getBodyParts(); i > 0; i--) {
            if ((model.getSnakeBody()[0][0] == model.getSnakeBody()[i][0]) && 
                (model.getSnakeBody()[0][1] == model.getSnakeBody()[i][1])) {
                model.setRunning(false);
            }
        }
        
        if (model.getSnakeBody()[0][0] < 0 || 
            model.getSnakeBody()[0][0] >= model.getWidth() || 
            model.getSnakeBody()[0][1] < 0 || 
            model.getSnakeBody()[0][1] >= model.getHeight()) {
            model.setRunning(false);
        }
    }
    
    public void handleKeyPress(int keyCode) {
        if (!model.isRunning()) return;

        switch (keyCode) {
            case KeyEvent.VK_LEFT:
                if (model.getDirection() != 'R') model.setDirection('L');
                break;
            case KeyEvent.VK_RIGHT:
                if (model.getDirection() != 'L') model.setDirection('R');
                break;
            case KeyEvent.VK_UP:
                if (model.getDirection() != 'D') model.setDirection('U');
                break;
            case KeyEvent.VK_DOWN:
                if (model.getDirection() != 'U') model.setDirection('D');
                break;
        }
    }
    
    public void restartGame() {
        model.initGame();
    }
    
    public void initializeSnake() {
        model.initGame();
    }
}
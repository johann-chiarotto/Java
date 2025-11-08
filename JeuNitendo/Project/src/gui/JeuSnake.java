package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import controllers.JeuSnakeController;
import models.JeuSnakeModel;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.Random;

public class JeuSnake extends JFrame {
    private Image backgroundImage;
    private JeuSnakeModel model;
    private JeuSnakeController controller;
    private GamePanel gamePanel;
    private JLabel scoreLabel;
    private JLabel levelLabel;
    private JButton startButton;
    private boolean gameStarted = false;

    public JeuSnake() {
        model = new JeuSnakeModel();
        controller = new JeuSnakeController(model);
        
        setTitle("Snake");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        
        gamePanel = new GamePanel(model);
        add(gamePanel, BorderLayout.CENTER);
        
        JPanel infoPanel = new JPanel(new GridLayout(1, 2));
        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        levelLabel = new JLabel("Niveau: 1", SwingConstants.CENTER);
        infoPanel.add(scoreLabel);
        infoPanel.add(levelLabel);
        add(infoPanel, BorderLayout.NORTH);

        JPanel controlPanel = new JPanel(new GridLayout(1, 3));
        startButton = new JButton("Lancer");
        JButton restartButton = new JButton("Relancer");
        JButton quitButton = new JButton("Quitter");

        startButton.addActionListener(e -> {
            startGame();
        });

        restartButton.addActionListener(e -> {
            controller.restartGame();
            startGame();
        });

        quitButton.addActionListener(e -> dispose());

        controlPanel.add(startButton);
        controlPanel.add(restartButton);
        controlPanel.add(quitButton);
        add(controlPanel, BorderLayout.SOUTH);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (gameStarted) {
                    controller.handleKeyPress(e.getKeyCode());
                }
            }
        });

        model.setRunning(false);
        gameStarted = false;
        
        setFocusable(true);
        requestFocusInWindow();
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
        
        new Timer(100, e -> {
            if (model.isRunning()) {
                controller.update();
            }
            gamePanel.repaint();
            updateUI();
        }).start();
    }
    
    private void startGame() {
        if (!gameStarted) {
            controller.initializeSnake();
        }
        gameStarted = true;
        model.setRunning(true);
        startButton.setEnabled(false);
        requestFocusInWindow();
    }
    
    private void updateUI() {
        scoreLabel.setText("Score: " + model.getScore());
        levelLabel.setText("Niveau: " + model.getLevel());
    }
    
    private class GamePanel extends JPanel {
    private final JeuSnakeModel model;
    private Image backgroundImage;
    private Image foodImage;
    private Image headImage;
    private Image[] bodyImages;
    
    public GamePanel(JeuSnakeModel model) {
        this.model = model;
        setPreferredSize(new Dimension(model.getWidth(), model.getHeight()));

        try {
            // Charger l'image de fond
            backgroundImage = ImageIO.read(new File("assets/snake-bg.png"));
            backgroundImage = backgroundImage.getScaledInstance(model.getWidth(), model.getHeight(), Image.SCALE_SMOOTH);
            
            // Charger la nourriture
            foodImage = ImageIO.read(new File("assets/coin-food.png"));
            foodImage = foodImage.getScaledInstance(model.getTileSize(), model.getTileSize(), Image.SCALE_SMOOTH);
            
            // Charger la tête
            headImage = ImageIO.read(new File("assets/Snake/tete-snake.png"));
            headImage = headImage.getScaledInstance(model.getHeadSize(), model.getHeadSize(), Image.SCALE_SMOOTH);
            
            // Charger les parties du corps
            bodyImages = new Image[8];
            for (int i = 0; i < 8; i++) {
                bodyImages[i] = ImageIO.read(new File("assets/Snake/corp-snake" + (i+1) + ".png"));
                bodyImages[i] = bodyImages[i].getScaledInstance(model.getTileSize(), model.getTileSize(), Image.SCALE_SMOOTH);
            }
        } catch (IOException e) {
            e.printStackTrace();
            backgroundImage = null;
            foodImage = null;
            headImage = null;
            bodyImages = null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Dessiner le fond
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, this);
        } else {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        // Dessiner la nourriture
        if (foodImage != null) {
            g.drawImage(foodImage, model.getFoodX(), model.getFoodY(), this);
        } else {
            g.setColor(Color.RED);
            g.fillOval(model.getFoodX(), model.getFoodY(), model.getTileSize(), model.getTileSize());
        }
        
        // Dessiner le serpent
        if (gameStarted) {
            int[][] body = model.getSnakeBody();
            for (int i = 0; i < model.getBodyParts(); i++) {
                if (i == 0) { // Tête
                    if (headImage != null) {
                        int headSize = model.getHeadSize();
                        int offset = (headSize - model.getTileSize()) / 2;
                        g.drawImage(headImage, 
                                   body[i][0] - offset, 
                                   body[i][1] - offset, 
                                   this);
                    } else {
                        g.setColor(Color.GREEN);
                        g.fillRect(body[i][0], body[i][1], model.getTileSize(), model.getTileSize());
                    }
                } else { // Corps
                    if (bodyImages != null) {
                        int randomIndex = (int)(Math.random() * 8);
                        g.drawImage(bodyImages[randomIndex], 
                                   body[i][0], 
                                   body[i][1], 
                                   this);
                    } else {
                        g.setColor(new Color(45, 180, 0));
                        g.fillRect(body[i][0], body[i][1], model.getTileSize(), model.getTileSize());
                    }
                }
            }
        }
            
            if (!model.isRunning() && gameStarted) {
                gameOver(g);
            }
            
            if (!gameStarted) {
                readyMessage(g);
            }
        }
        
        private void readyMessage(Graphics g) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, getWidth(), getHeight());
            
            g.setColor(Color.WHITE);
            g.setFont(new Font("Ink Free", Font.BOLD, 50));
            FontMetrics metrics = g.getFontMetrics();
            String message = "Bienvenue Sur Snake";
            g.drawString(message, 
                (getWidth() - metrics.stringWidth(message)) / 2,
                getHeight() / 2);
        }
        
        private void gameOver(Graphics g) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, getWidth(), getHeight());
            
            g.setColor(Color.RED);
            g.setFont(new Font("Ink Free", Font.BOLD, 75));
            FontMetrics metrics = g.getFontMetrics();
            g.drawString("Game Over", 
                (getWidth() - metrics.stringWidth("Game Over")) / 2,
                getHeight() / 2);
            
            g.setColor(Color.WHITE);
            g.setFont(new Font("Ink Free", Font.BOLD, 30));
            String scoreText = "Score Final: " + model.getScore();
            g.drawString(scoreText,
                (getWidth() - metrics.stringWidth(scoreText)) / 2,
                getHeight() / 2 + 50);
        }
    }
}
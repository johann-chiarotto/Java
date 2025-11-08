package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import javax.imageio.ImageIO;
import javax.swing.Timer;

public class JeuMotus extends JFrame {
    private static final String[] DEFAULT_WORDS = {"CHANTER", "JARDIN", "SOLEIL", "MONTAGNE", "LUMIERE"};
    private static final int MAX_ATTEMPTS = 6;
    private static final Color GREEN = new Color(0, 180, 0);
    private static final Color YELLOW = new Color(255, 255, 0);
    private static final Color GRAY = new Color(200, 200, 200);
    private String secretWord;
private int currentAttempt = 0;
private int score = 0;
private JTextField[][] letterFields;
private FenetrePrincipale menuPrincipal;
private JLabel essaisLabel;
private Image backgroundImage;
private Image marioImage;

public JeuMotus(FenetrePrincipale menu) {
    this.menuPrincipal = menu;
    secretWord = selectRandomWord();
    loadScore();
    loadImages();
    setupUI();
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setResizable(false);
    addWindowListener(new WindowAdapter() {
        @Override
        public void windowClosed(WindowEvent e) {
            if (menuPrincipal != null) {
                menuPrincipal.setVisible(true);
            }
        }
    });
}

private void loadImages() {
    try {
        backgroundImage = ImageIO.read(new File("assets/Motus/background.png"));
        marioImage = ImageIO.read(new File("assets/Motus/Mario-baby.png"));
    } catch (IOException e) {
        backgroundImage = null;
        marioImage = null;
    }
}

private String selectRandomWord() {
    try {
        List<String> words = Files.readAllLines(Paths.get("assets/Motus/words.txt"));
        return words.get(new Random().nextInt(words.size())).toUpperCase();
    } catch (IOException e) {
        JOptionPane.showMessageDialog(this, "Utilisation des mots par defaut");
        return DEFAULT_WORDS[new Random().nextInt(DEFAULT_WORDS.length)];
    }
}

private void loadScore() {
    try (ObjectInputStream ois = new ObjectInputStream(
            new FileInputStream("assets/Motus/score.dat"))) {
        score = ois.readInt();
    } catch (IOException e) {
        score = 0;
    }
    updateTitle();
}

private void saveScore() {
    try (ObjectOutputStream oos = new ObjectOutputStream(
            new FileOutputStream("assets/Motus/score.dat"))) {
        oos.writeInt(score);
    } catch (IOException e) {
        System.err.println("Erreur sauvegarde score");
    }
}

private void setupUI() {
    setTitle("Motus Pro - Score: " + score);
    setSize(1000, 700);
    setLayout(new BorderLayout(10, 10));

    // Panel principal avec fond d'écran
    JPanel mainPanel = new JPanel(new BorderLayout()) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    };
    mainPanel.setOpaque(false);

    JPanel leftPanel = new JPanel(new BorderLayout()) {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (marioImage != null) {
            int width = 250;
            int height = (int) (width * ((double) marioImage.getHeight(null) / marioImage.getWidth(null)));
            g.drawImage(marioImage, 10, (getHeight() - height) / 2, width, height, this);
        }
    }
};
    leftPanel.setPreferredSize(new Dimension(200, 0));
    leftPanel.setOpaque(false);

    JPanel rightPanel = new JPanel(new BorderLayout());
    rightPanel.setOpaque(false);
    rightPanel.setPreferredSize(new Dimension(300, 0));

    JTextArea rulesArea = new JTextArea();
    rulesArea.setEditable(false);
    rulesArea.setLineWrap(true);
    rulesArea.setWrapStyleWord(true);
    rulesArea.setFont(new Font("Arial", Font.PLAIN, 14));
    rulesArea.setForeground(Color.WHITE);
    rulesArea.setBackground(new Color(0, 0, 0, 150));
    rulesArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    
    String rulesText = "Regles du Motus:\n\n" +
                      "1. Trouvez le mot mystere en " + MAX_ATTEMPTS + " essais maximum\n" +
                      "2. Le mot contient " + secretWord.length() + " lettres\n" +
                      "3. La premiere lettre est donnee\n" +
                      "4. Les lettres en vert sont bien placees\n" +
                      "5. Les lettres en jaune sont presentes mais mal placees\n" +
                      "6. Les lettres en gris sont absentes du mot";
    
    rulesArea.setText(rulesText);
    
    JScrollPane scrollPane = new JScrollPane(rulesArea);
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    rightPanel.add(scrollPane, BorderLayout.CENTER);

    // Panel central avec le jeu
    JPanel centerPanel = new JPanel(new BorderLayout());
    centerPanel.setOpaque(false);

    JPanel topPanel = new JPanel(new BorderLayout());
    topPanel.setOpaque(false);

    essaisLabel = new JLabel("Essais restants : " + (MAX_ATTEMPTS - currentAttempt), SwingConstants.RIGHT);
    essaisLabel.setFont(new Font("Arial", Font.BOLD, 16));
    essaisLabel.setForeground(Color.WHITE);
    essaisLabel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Color.BLACK, 2), // Contour noir épais
        BorderFactory.createEmptyBorder(5, 10, 5, 10) // Marge intérieure
    ));
    essaisLabel.setOpaque(true);
    essaisLabel.setBackground(new Color(70, 70, 70)); // Fond gris uni
    topPanel.add(essaisLabel, BorderLayout.EAST);
    centerPanel.add(topPanel, BorderLayout.NORTH);

    letterFields = new JTextField[MAX_ATTEMPTS][secretWord.length()];

    JPanel contentPanel = new JPanel();
    contentPanel.setLayout(new GridLayout(MAX_ATTEMPTS, 1, 5, 5));
    contentPanel.setOpaque(false);

    for (int row = 0; row < MAX_ATTEMPTS; row++) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        rowPanel.setOpaque(false);
        for (int col = 0; col < secretWord.length(); col++) {
            letterFields[row][col] = createLetterField(row, col);
            rowPanel.add(letterFields[row][col]);
        }
        contentPanel.add(rowPanel);
    }

    centerPanel.add(contentPanel, BorderLayout.CENTER);

    letterFields[0][0].setText(String.valueOf(secretWord.charAt(0)));
    letterFields[0][0].setEditable(false);
    letterFields[0][0].setBackground(Color.LIGHT_GRAY);

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
    buttonPanel.setOpaque(false);

    JButton submitButton = new JButton("Valider");
    submitButton.setBackground(new Color(100, 100, 100));
    submitButton.setOpaque(true);
    submitButton.setBorderPainted(true);
    submitButton.setForeground(Color.WHITE);
    submitButton.setFocusPainted(false);
    submitButton.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 2));
    submitButton.setFont(new Font("Arial", Font.BOLD, 14));
    submitButton.setPreferredSize(new Dimension(100, 30));
    submitButton.addActionListener(e -> checkAttempt());
    buttonPanel.add(submitButton);

    JButton quitButton = new JButton("Quitter");
    quitButton.setBackground(new Color(100, 100, 100));
    quitButton.setOpaque(true);
    quitButton.setBorderPainted(true);
    quitButton.setForeground(Color.WHITE);
    quitButton.setFocusPainted(false);
    quitButton.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 2));
    quitButton.setFont(new Font("Arial", Font.BOLD, 14));
    quitButton.setPreferredSize(new Dimension(100, 30));
    quitButton.addActionListener(e -> {
        saveScore();
        dispose();
        if (menuPrincipal != null) {
            menuPrincipal.setVisible(true);
        }
    });
    buttonPanel.add(quitButton);

    centerPanel.add(buttonPanel, BorderLayout.SOUTH);

    mainPanel.add(leftPanel, BorderLayout.WEST);
    mainPanel.add(centerPanel, BorderLayout.CENTER);
    mainPanel.add(rightPanel, BorderLayout.EAST);

    add(mainPanel);

    SwingUtilities.invokeLater(() -> {
        if (secretWord.length() > 1) {
            letterFields[0][1].requestFocus();
        }
    });
}

private JTextField createLetterField(int row, int col) {
    JTextField field = new JTextField(1);
    field.setFont(new Font("Arial", Font.BOLD, 28));
    field.setHorizontalAlignment(JTextField.CENTER);
    field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.DARK_GRAY, 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)));
    field.setEditable(row == 0);

    field.addKeyListener(new KeyAdapter() {
        @Override
        public void keyTyped(KeyEvent e) {
            if (field.getText().length() >= 1) {
                e.consume();
                return;
            }

            char c = e.getKeyChar();
            if (!Character.isLetter(c)) {
                e.consume();
            } else {
                SwingUtilities.invokeLater(() -> {
                    field.setText(String.valueOf(c).toUpperCase());
                    moveFocusForward(row, col);
                });
            }
        }

        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && field.getText().isEmpty()) {
                moveFocusBackward(row, col);
            } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                checkAttempt();
            }
        }
    });

    return field;
}

private void moveFocusForward(int row, int col) {
    if (col < secretWord.length() - 1) {
        letterFields[row][col + 1].requestFocus();
    }
}

private void moveFocusBackward(int row, int col) {
    if (col > 0) {
        letterFields[row][col - 1].requestFocus();
    }
}

private void checkAttempt() {
    StringBuilder guessBuilder = new StringBuilder();
    for (int col = 0; col < secretWord.length(); col++) {
        String letter = letterFields[currentAttempt][col].getText();
        if (letter.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Remplissez toutes les lettres");
            return;
        }
        guessBuilder.append(letter);
    }
    String guess = guessBuilder.toString();

    boolean[] secretChecked = new boolean[secretWord.length()];
    boolean[] guessChecked = new boolean[secretWord.length()];

    // Check for correct letters in correct positions first
    for (int i = 0; i < secretWord.length(); i++) {
        if (guess.charAt(i) == secretWord.charAt(i)) {
            styleField(letterFields[currentAttempt][i], GREEN, Color.WHITE);
            secretChecked[i] = true;
            guessChecked[i] = true;

            if (currentAttempt < MAX_ATTEMPTS - 1) {
                letterFields[currentAttempt + 1][i].setText(String.valueOf(guess.charAt(i)));
                letterFields[currentAttempt + 1][i].setEditable(false);
            }
        }
    }

    // Check for correct letters in wrong positions
    for (int i = 0; i < guess.length(); i++) {
        if (!guessChecked[i]) {
            boolean found = false;
            for (int j = 0; j < secretWord.length(); j++) {
                if (!secretChecked[j] && guess.charAt(i) == secretWord.charAt(j)) {
                    styleField(letterFields[currentAttempt][i], YELLOW, Color.BLACK);
                    secretChecked[j] = true;
                    found = true;
                    break;
                }
            }
            if (!found) {
                styleField(letterFields[currentAttempt][i], GRAY, Color.BLACK);
            }
        }
    }

    if (guess.equals(secretWord)) {
        score++;
        saveScore();
        updateTitle();
        JOptionPane.showMessageDialog(this, "Victoire ! Score: " + score);
        askRestart();
        return;
    }

    currentAttempt++;
    essaisLabel.setText("Essais restants : " + (MAX_ATTEMPTS - currentAttempt));

    if (currentAttempt >= MAX_ATTEMPTS) {
        score = 0;
        saveScore();
        updateTitle();
        blinkLastLine();
        JOptionPane.showMessageDialog(this, "Defaite ! Le mot etait : " + secretWord);
        askRestart();
    } else {
        for (int col = 0; col < secretWord.length(); col++) {
            if (letterFields[currentAttempt][col].getText().isEmpty()) {
                letterFields[currentAttempt][col].setEditable(true);
            }
        }
        letterFields[currentAttempt][0].requestFocus();
    }
}

private void blinkLastLine() {
    Timer timer = new Timer(500, null);
    final int row = currentAttempt - 1;
    final int[] count = {0};

    timer.addActionListener(e -> {
        Color c = (count[0] % 2 == 0) ? Color.RED : Color.WHITE;
        for (int col = 0; col < secretWord.length(); col++) {
            letterFields[row][col].setBackground(c);
        }
        count[0]++;
        if (count[0] >= 6) {
            timer.stop();
        }
    });

    timer.start();
}

private void styleField(JTextField field, Color bg, Color fg) {
    field.setBackground(bg);
    field.setForeground(fg);
    field.setEditable(false);
    field.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
}

private void updateTitle() {
    setTitle("Motus Pro - Score: " + score);
}

private void askRestart() {
    Object[] options = {"Rejouer", "Menu Principal", "Quitter"};
    int choice = JOptionPane.showOptionDialog(
            this,
            "Score actuel: " + score,
            "Partie terminee",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]);

    if (choice == 0) {
        dispose();
        new JeuMotus(menuPrincipal).setVisible(true);
    } else if (choice == 1) {
        dispose();
        FenetrePrincipale.restartMenu();
    } else {
        saveScore();
        System.exit(0);
    }
}

private static String colorToHex(Color color) {
    return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
}

public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        JeuMotus frame = new JeuMotus(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    });
}
}
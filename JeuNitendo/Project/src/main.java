import gui.FenetrePrincipale; // Ajout de l'import
import javax.swing.*;

public class main {
    public static void Main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FenetrePrincipale frame = new FenetrePrincipale();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        });
    }
}
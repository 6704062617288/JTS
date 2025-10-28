import javax.swing.*;
import java.awt.*;

class GameFrame extends JFrame {
    public GameFrame() {
        super("Jump To Survive");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        GamePanel panel = new GamePanel();
        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
    }
}
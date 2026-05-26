import javax.swing.JFrame;

public class GameMain {

    public static void main(String[] args) {

        JFrame frame = new JFrame("Pac-Man");

        PacMan game = new PacMan();

        frame.add(game);

        frame.pack();

        frame.setLocationRelativeTo(null);

        frame.setResizable(false);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setVisible(true);
    }
}
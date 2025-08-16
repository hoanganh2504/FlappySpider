
package app;

import app.dangnhap.LoginFrame;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;


/**
 *
 * @author 
 */
public class App {

    /**
     * @param args the command line arguments
     */

      
         private static JFrame frame;
    private static FlappyBird flappyBird;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }

    public static void startGame() {
        int boardWidth = 1080;
        int boardHeight = 1000;

        frame = new JFrame("Spider-Man");
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        flappyBird = new FlappyBird();
        frame.add(flappyBird);
        frame.pack();
        frame.setVisible(true);

        flappyBird.requestFocus();
    }
          }
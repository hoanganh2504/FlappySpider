package app;

import app.bangxephang.HighScoreManager;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import java.awt.Toolkit;
import javax.sound.sampled.*;
import java.io.IOException;
import java.net.URL;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    private HighScoreManager highScoreManager;
    private JButton viewHighScoresButton;
    private String userName;
    private int originalX;
    private int originalY;

    // Biến để lưu trữ giá trị khi rung màn hình
    private int shakeMagnitude = 7; // Độ lớn của rung (giảm dần sau mỗi lần rung)
    private int shakeDuration =300; // Thời gian rung (tổng thời gian sẽ chia đều cho số lần rung)
    private long startTime = -1; // 
  //* z
  
    int boardWidth = 1080;
    int boardHeight = 1000;

    // images
    Image backgroundImg;
    Image birdImg;
    Image topPipeImg;
    Image bottomPipeImg;
    Image character1Img;
    Image character2Img;
    Image character3Img;

    // lớp 
    int birdX = boardWidth / 8;
    int birdY = boardWidth / 2;
    int birdWidth = 85;
    int birdHeight = 75;

    class Bird {
        int x = birdX;
        int y = birdY;
        int width = birdWidth;
        int height = birdHeight;
        Image img;

        Bird(Image img) {
            this.img = img;
        }
    }

    // pipe class
    int pipeX = boardWidth;
    int pipeY = 0;
    int pipeWidth = 64; // scaled by 1/6
    int pipeHeight = 512;

    class Pipe {
        int x = pipeX;
        int y = pipeY;
        int width = pipeWidth;
        int height = pipeHeight;
        Image img;
        boolean passed = false;

        Pipe(Image img) {
            this.img = img;
        }
    }

    // game logic
    Bird bird;
    int velocityX = -4; // Tốc độ chuyển ống về bên trái (simulates bird moving right)
    int velocityY = 0; // move bird up/down speed.
    int gravity = 1;

    ArrayList<Pipe> pipes;
    Random random = new Random();

    Timer gameLoop;
    Timer placePipeTimer;
    boolean gameOver = false;
    double score = 0;

    JButton startButton;
    JButton restartButton;
    JButton settingsButton;
    JLabel scoreLabel;
    JDialog settingsDialog;
    JSlider soundSlider;

    // Character selection dialog components
    JDialog characterSelectionDialog;
    JRadioButton character1;
    JRadioButton character2;
    JRadioButton character3;

    FlappyBird() {

    this.userName = userName;
        highScoreManager = new HighScoreManager();        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setFocusable(true);
        setLayout(null); // Use absolute positioning for buttons
        addKeyListener(this);

        // load images
        backgroundImg = new ImageIcon(getClass().getResource("./bgbuilding.jpg")).getImage();
        birdImg = new ImageIcon(getClass().getResource("./spiderman.png")).getImage();
        topPipeImg = new ImageIcon(getClass().getResource("./quayxuong.png")).getImage();
        bottomPipeImg = new ImageIcon(getClass().getResource("./quaylen.png")).getImage();
        
   

        // Bird
        bird = new Bird(birdImg);
        pipes = new ArrayList<>();

        // place pipes timer
        placePipeTimer = new Timer(1500, (ActionEvent e) -> {
            placePipes();
        });

        // game timer
        gameLoop = new Timer(1000 / 60, this); // how long it takes to start timer, milliseconds gone between frames

        // Start button
        startButton = new JButton("Bắt đầu");
        startButton.setBounds(boardWidth / 2 - 50, boardHeight / 2 - 25, 100, 50);
        startButton.setFocusPainted(false);
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startGame();
            }
        });
        add(startButton);

        // Restart button
        restartButton = new JButton("Chơi lại");
        restartButton.setBounds(boardWidth / 2 - 50, boardHeight / 2 + 25, 100, 50);
        restartButton.setFocusPainted(false);
        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                restartGame();
            }
        });
        restartButton.setVisible(false);
        add(restartButton);

        // Score label
        scoreLabel = new JLabel("", SwingConstants.CENTER);
        scoreLabel.setBounds(boardWidth / 2 - 50, boardHeight / 2 - 75, 100, 50);
        scoreLabel.setFont(new Font("Trade Winds", Font.BOLD, 20));
        scoreLabel.setForeground(Color.BLACK);
        scoreLabel.setVisible(false);
        add(scoreLabel);

        // Settings button
        settingsButton = new JButton("Cài đặt");
        settingsButton.setBounds(boardWidth - 120, 10, 100, 50);
        settingsButton.setFocusPainted(false);
        settingsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openSettingsDialog();
            }
        });
        add(settingsButton);

        // Settings dialog
        settingsDialog = new JDialog();
        settingsDialog.setSize(300, 200);
        settingsDialog.setLayout(new GridLayout(4, 1));
        settingsDialog.setModal(true);
        settingsDialog.setLocationRelativeTo(null);

        // Sound slider
        soundSlider = new JSlider(0, 100, 50);
        soundSlider.setMajorTickSpacing(10);
        soundSlider.setPaintTicks(true);
        soundSlider.setPaintLabels(true);

        // Add components to settings dialog
        settingsDialog.add(new JLabel("Âm thanh"));
        settingsDialog.add(soundSlider);

        JButton continueButton = new JButton("Tiếp tục");
        continueButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                settingsDialog.setVisible(false);
                gameLoop.start();
                placePipeTimer.start();
            }
        });
        settingsDialog.add(continueButton);

        JButton exitButton = new JButton("Thoát");
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        settingsDialog.add(exitButton);

        // View High Scores button
        viewHighScoresButton = new JButton("Xem bảng xếp hạng");
        viewHighScoresButton.setBounds(boardWidth / 2 - 75, boardHeight / 2 + 100, 150, 50);
        viewHighScoresButton.setFocusPainted(false);
        viewHighScoresButton.setVisible(false);
        viewHighScoresButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showHighScores();
            }
        });
        add(viewHighScoresButton);

        // Nút chọn nhân vật
        JButton characterSelectionButton = new JButton("Chọn nhân vật");
        characterSelectionButton.setBounds(boardWidth - 120, 70, 100, 50);
        characterSelectionButton.setFocusPainted(false);
        characterSelectionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openCharacterSelectionDialog();
            }
        });
        add(characterSelectionButton);
    }

    void placePipes() {
        int randomPipeY = (int) (pipeY - pipeHeight / 4 - Math.random() * (pipeHeight / 2));
        int openingSpace = boardHeight / 4;

        Pipe topPipe = new Pipe(topPipeImg);
        topPipe.y = randomPipeY;
        pipes.add(topPipe);

        Pipe bottomPipe = new Pipe(bottomPipeImg);
        bottomPipe.y = topPipe.y + pipeHeight + openingSpace;
        pipes.add(bottomPipe);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        // background
        g.drawImage(backgroundImg, 0, 0, this.boardWidth, this.boardHeight, null);

        // bird
        g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);

        // draw rope
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(Color.BLACK);
        float[] dashPattern = {10, 10}; // length of dash and gap
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, dashPattern, 0));
        g2d.drawLine(bird.x + bird.width / 2, bird.y, bird.x + bird.width / 2, 0);

        // pipes
        for (Pipe pipe : pipes) {
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }

        // score display
        if (!gameOver) {
            drawScore(g);
     
        }
    }

    private void drawScore(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(new Color(0, 0, 0, 128)); // Semi-transparent background
        g2d.fillRoundRect(10, 10, 150, 50, 10, 10);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Trade Winds", Font.BOLD, 32));
        g2d.drawString(String.valueOf((int) score), 20, 45);
    }

    public void move() {
        // Increase speed after 30 points
        if (score >= 15 && velocityX > -10) {
            velocityX -= 0.5; // increase speed by increasing the magnitude of velocityX
            gravity += 0.5; // increase gravity to make the game harder
        }

        // move bird down due to gravity
        bird.y += velocityY;
        velocityY += gravity;

        // move pipes to the left
        for (Pipe pipe : pipes) {
            pipe.x += velocityX;
        }

        // check for collisions with pipes
        checkCollision();
    }

    public void checkCollision() {
        for (Pipe pipe : pipes) {
            if (bird.x + bird.width > pipe.x && bird.x < pipe.x + pipe.width &&
                bird.y + bird.height > pipe.y && bird.y < pipe.y + pipe.height) {
                endGame();
            }
        }

        // kiểm tra nếu con chim đụng đất hoặc đỉnh của bảng
        if (bird.y + bird.height > boardHeight || bird.y < 0) {
            endGame();
        }

        // kiểm tra nếu con chim đã bay qua các ống
        for (int i = 0; i < pipes.size(); i += 2) {
            Pipe bottomPipe = pipes.get(i);
            Pipe topPipe = pipes.get(i + 1);

            if (!bottomPipe.passed && bird.x > bottomPipe.x + bottomPipe.width) {
                bottomPipe.passed = true;
                topPipe.passed = true;
                score++;
            }
            
        }
    }

    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
    }

    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        
        if (code == KeyEvent.VK_SPACE) {
            velocityY = -10; // tốc độ lên xuống của chim
           
        } else if (code == KeyEvent.VK_ESCAPE) {
            pauseGame();
        }
    } 
    

    public void keyReleased(KeyEvent e) {
        // No action needed on key release
    }

    public void keyTyped(KeyEvent e) {
        // No action needed on key typed
    }

    private void startGame() {
        gameOver = false;
        score = 0;
        bird.y = boardHeight / 2;
        pipes.clear();
        startButton.setVisible(false);
        restartButton.setVisible(false);
        scoreLabel.setVisible(false);
        viewHighScoresButton.setVisible(false);
        gameLoop.start();
        placePipeTimer.start();
    }

    private void restartGame() {
        gameOver = false;
        score = 0;
        bird.y = boardHeight / 2;
        pipes.clear();
        restartButton.setVisible(false);
        scoreLabel.setVisible(false);
        viewHighScoresButton.setVisible(false);
        gameLoop.start();
        placePipeTimer.start();
    }

    private void pauseGame() {
        gameLoop.stop();
        placePipeTimer.stop();
        settingsDialog.setVisible(true);
    }

     private void endGame() {
        gameLoop.stop();
        placePipeTimer.stop();
        gameOver = true;
        highScoreManager.addHighScore((int) score);
        scoreLabel.setText("Điểm: " + (int) score);
        scoreLabel.setVisible(true);
        restartButton.setVisible(true);
        viewHighScoresButton.setVisible(true);
        shakeScreen();
    }

    private void showHighScores() {
        List<Integer> highScores = highScoreManager.getHighScores();
        StringBuilder highScoresMessage = new StringBuilder("<html><body><h2>Bảng xếp hạng:</h2><ul>");
        for (int i = 0; i < highScores.size(); i++) {
            highScoresMessage.append("<li>").append(highScores.get(i)).append("</li>");
        }
        highScoresMessage.append("</ul></body></html>");
        JOptionPane.showMessageDialog(this, highScoresMessage.toString(), "Bảng xếp hạng", JOptionPane.INFORMATION_MESSAGE);
    }
    private void openSettingsDialog() {
        pauseGame();
    }

     
    private void openCharacterSelectionDialog() {
        gameLoop.stop();
        placePipeTimer.stop();

        characterSelectionDialog = new JDialog();
        characterSelectionDialog.setSize(400, 300);
        characterSelectionDialog.setLayout(new GridLayout(5, 2));
        characterSelectionDialog.setModal(true);
        characterSelectionDialog.setLocationRelativeTo(null);

        character1 = new JRadioButton("Nhân vật 1");
        character1Img = new ImageIcon(getClass().getResource("./spiderman.png")).getImage();
        JLabel character1Preview = new JLabel(new ImageIcon(character1Img));

        character2 = new JRadioButton("Nhân vật 2");
        character2Img = new ImageIcon(getClass().getResource("./nhen2.png")).getImage();
        JLabel character2Preview = new JLabel(new ImageIcon(character2Img));

        character3 = new JRadioButton("Nhân vật 3");
        character3Img = new ImageIcon(getClass().getResource("./nguoinhen3.png")).getImage();
        JLabel character3Preview = new JLabel(new ImageIcon(character3Img));

        ButtonGroup group = new ButtonGroup();
        group.add(character1);
        group.add(character2);
        group.add(character3);

        JButton selectButton = new JButton("Chọn");
        selectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (character1.isSelected()) {
                    bird.img = character1Img;
                } else if (character2.isSelected()) {
                    bird.img = character2Img;
                } else if (character3.isSelected()) {
                    bird.img = character3Img;
                }
                
                characterSelectionDialog.setVisible(false);
                gameLoop.start();
                placePipeTimer.start();
            }
            public void playSound(String soundFile) {
        try {
            URL soundURL = getClass().getResource(soundFile);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundURL);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }
        });

        characterSelectionDialog.add(character1);
        characterSelectionDialog.add(character1Preview);
        characterSelectionDialog.add(character2);
        characterSelectionDialog.add(character2Preview);
        characterSelectionDialog.add(character3);
        characterSelectionDialog.add(character3Preview);
        characterSelectionDialog.add(selectButton);

        characterSelectionDialog.setVisible(true);
    }
    private void shakeScreen() {
        // Lấy ra cửa sổ gốc
        JFrame window = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            // Lấy ra kích thước ban đầu của cửa sổ
            Point originalLocation = window.getLocation();
            originalX = originalLocation.x;
            originalY = originalLocation.y;

            // Nếu startTime chưa được thiết lập, đặt giá trị ban đầu
            if (startTime == -1) {
                startTime = System.currentTimeMillis();
            }

            // Tính toán thời gian đã trôi qua từ khi bắt đầu
            long elapsedTime = System.currentTimeMillis() - startTime;

            // Nếu đã vượt quá thời gian rung, kết thúc rung
            if (elapsedTime >= shakeDuration) {
                startTime = -1; // Đặt lại startTime để chuẩn bị cho lần rung tiếp theo
                window.setLocation(originalX, originalY); // Đặt lại vị trí cửa sổ về vị trí gốc
                return;
            }
            

            // Lấy ra một giá trị rung ngẫu nhiên
            int shakeX = originalX + (int) (Math.random() * shakeMagnitude * 2 - shakeMagnitude);
            int shakeY = originalY + (int) (Math.random() * shakeMagnitude * 2 - shakeMagnitude);

            // Đặt vị trí mới của cửa sổ
            window.setLocation(shakeX, shakeY);

            // Lặp lại quá trình rung sau một khoảng thời gian ngắn
            Timer timer = new Timer(20, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    shakeScreen();
                }
            });
            timer.setRepeats(false); // Chỉ chạy một lần
            timer.start();
        }
    }
}
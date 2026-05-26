import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import javax.swing.*;

public class PacMan extends JPanel implements ActionListener, KeyListener {

    private int rowCount = 21;
    private int columnCount = 19;
    private int tileSize = 32;

    private int boardWidth = columnCount * tileSize;
    private int boardHeight = rowCount * tileSize;

    private Image wallImage;
    private Image blueGhostImage;
    private Image orangeGhostImage;
    private Image pinkGhostImage;
    private Image redGhostImage;

    private Image pacmanUpImage;
    private Image pacmanDownImage;
    private Image pacmanLeftImage;
    private Image pacmanRightImage;

    private String[] tileMap = {
        "XXXXXXXXXXXXXXXXXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X                 X",
        "X XX X XXXXX X XX X",
        "X    X       X    X",
        "XXXX XXXX XXXX XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXrXX X XXXX",
        "X       bpo       X",
        "XXXX X XXXXX X XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXXXX X XXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X  X     P     X  X",
        "XX X X XXXXX X X XX",
        "X    X   X   X    X",
        "X XXXXXX X XXXXXX X",
        "X                 X",
        "XXXXXXXXXXXXXXXXXXX"
    };

    HashSet<Rectangle> walls;
    HashSet<Rectangle> foods;

    HashSet<Ghost> ghosts;
    Player pacman;

    Timer gameLoop;

    int score = 0;
    int lives = 3;
    boolean gameOver = false;

    public PacMan() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        addKeyListener(this);
        setFocusable(true);

        loadImages();
        loadMap();

        gameLoop = new Timer(50, this);
        gameLoop.start();
    }

    private void loadImages() {
        wallImage = new ImageIcon(getClass().getResource("./wall.png")).getImage();

        blueGhostImage = new ImageIcon(getClass().getResource("./blueGhost.png")).getImage();
        orangeGhostImage = new ImageIcon(getClass().getResource("./orangeGhost.png")).getImage();
        pinkGhostImage = new ImageIcon(getClass().getResource("./pinkGhost.png")).getImage();
        redGhostImage = new ImageIcon(getClass().getResource("./redGhost.png")).getImage();

        pacmanUpImage = new ImageIcon(getClass().getResource("./pacmanUp.png")).getImage();
        pacmanDownImage = new ImageIcon(getClass().getResource("./pacmanDown.png")).getImage();
        pacmanLeftImage = new ImageIcon(getClass().getResource("./pacmanLeft.png")).getImage();
        pacmanRightImage = new ImageIcon(getClass().getResource("./pacmanRight.png")).getImage();
    }

    private void loadMap() {
        walls = new HashSet<>();
        foods = new HashSet<>();
        ghosts = new HashSet<>();

        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {

                char tile = tileMap[r].charAt(c);

                int x = c * tileSize;
                int y = r * tileSize;

                if (tile == 'X') {
                    walls.add(new Rectangle(x, y, tileSize, tileSize));
                }

                else if (tile == 'P') {
                    pacman = new Player(
                            pacmanRightImage,
                            x,
                            y,
                            tileSize,
                            tileSize,
                            tileSize / 4
                    );
                }

                else if (tile == 'b') {
                    ghosts.add(new Ghost(blueGhostImage, x, y, tileSize, tileSize, tileSize / 4));
                }

                else if (tile == 'o') {
                    ghosts.add(new Ghost(orangeGhostImage, x, y, tileSize, tileSize, tileSize / 4));
                }

                else if (tile == 'p') {
                    ghosts.add(new Ghost(pinkGhostImage, x, y, tileSize, tileSize, tileSize / 4));
                }

                else if (tile == 'r') {
                    ghosts.add(new Ghost(redGhostImage, x, y, tileSize, tileSize, tileSize / 4));
                }

                else if (tile == ' ') {
                    foods.add(new Rectangle(x + 14, y + 14, 4, 4));
                }
            }
        }

        for (Ghost ghost : ghosts) {
            ghost.randomDirection();
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    private void draw(Graphics g) {

        g.drawImage(
                pacman.image,
                pacman.x,
                pacman.y,
                pacman.width,
                pacman.height,
                null
        );

        for (Ghost ghost : ghosts) {
            g.drawImage(
                    ghost.image,
                    ghost.x,
                    ghost.y,
                    ghost.width,
                    ghost.height,
                    null
            );
        }

        g.setColor(Color.BLUE);

        for (Rectangle wall : walls) {
            g.drawImage(wallImage, wall.x, wall.y, wall.width, wall.height, null);
        }

        g.setColor(Color.WHITE);

        for (Rectangle food : foods) {
            g.fillRect(food.x, food.y, food.width, food.height);
        }

        g.setFont(new Font("Arial", Font.BOLD, 18));

        if (gameOver) {
            g.drawString("GAME OVER - Score: " + score, 20, 20);
        }
        else {
            g.drawString("Lives: " + lives + " Score: " + score, 20, 20);
        }
    }

    private void move() {

        pacman.move();

        checkWallCollision(pacman);

        for (Ghost ghost : ghosts) {

            // NEW FIX: Route side ghosts to the center of the ghost house before forcing them UP
            if (ghost.y == tileSize * 9 && ghost.x >= tileSize * 8 && ghost.x <= tileSize * 10) {
                int speed = tileSize / 4;
                
                if (ghost.x < tileSize * 9) {
                    // Ghost is on the left, move right
                    ghost.velocityX = speed;
                    ghost.velocityY = 0;
                    ghost.setDirection('R');
                } else if (ghost.x > tileSize * 9) {
                    // Ghost is on the right, move left
                    ghost.velocityX = -speed;
                    ghost.velocityY = 0;
                    ghost.setDirection('L');
                } else {
                    // Ghost is perfectly in the center, snap to grid and move UP
                    ghost.x = tileSize * 9;
                    ghost.velocityX = 0;
                    ghost.velocityY = -speed;
                    ghost.setDirection('U');
                }
            }

            ghost.move();

            boolean collided = false;

            for (Rectangle wall : walls) {
                if (wall.intersects(ghost.x, ghost.y, ghost.width, ghost.height) || ghost.x <= 0 || ghost.x + ghost.width >= boardWidth) {
                    collided = true;
                    break;
                }
            }

            if (collided) {
                // reverse movement
                ghost.x -= ghost.velocityX;
                ghost.y -= ghost.velocityY;
                // choose new random direction
                ghost.randomDirection();
            }

            // collision with pacman
            if (collision(pacman, ghost)) {
                lives--;

                if (lives <= 0) {
                    gameOver = true;
                    return;
                }
                resetPositions();
            }
        }
        
        Rectangle eatenFood = null;

        for (Rectangle food : foods) {
            if (food.intersects(
                    pacman.x,
                    pacman.y,
                    pacman.width,
                    pacman.height
            )) {
                eatenFood = food;
                score += 10;
            }
        }

        if (eatenFood != null) {
            foods.remove(eatenFood);
        }
    }

    private boolean checkWallCollision(Entity entity) {

        for (Rectangle wall : walls) {
            if (wall.intersects(
                    entity.x,
                    entity.y,
                    entity.width,
                    entity.height
            )) {
                entity.x -= entity.velocityX;
                entity.y -= entity.velocityY;
                return true;
            }
        }

        return false;
    }

    private boolean collision(Entity a, Entity b) {
        return a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y;
    }

    private void resetPositions() {
        pacman.reset();

        for (Ghost ghost : ghosts) {
            ghost.reset();
            ghost.randomDirection();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (!gameOver) {
            move();
        }

        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {

        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                pacman.setDirection('U');
                pacman.image = pacmanUpImage;
                break;

            case KeyEvent.VK_DOWN:
                pacman.setDirection('D');
                pacman.image = pacmanDownImage;
                break;

            case KeyEvent.VK_LEFT:
                pacman.setDirection('L');
                pacman.image = pacmanLeftImage;
                break;

            case KeyEvent.VK_RIGHT:
                pacman.setDirection('R');
                pacman.image = pacmanRightImage;
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}
}
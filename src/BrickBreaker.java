import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class BrickBreaker extends JPanel implements ActionListener, KeyListener {
    JFrame frame;
    Timer timer;
    int WIDTH = 600;
    int HEIGHT = 600;

    Rectangle paddle;
    Rectangle ball;
    int ballXDir = 1;
    int ballYDir = -2;

    ArrayList<Brick> bricks;
    int score = 0;
    boolean gameOver = false;
    boolean started = false;
    boolean paused = false;
    boolean win = false;

    Random rand = new Random();

    static class Brick {
        Rectangle rect;
        Color color;
        Brick(Rectangle r, Color c) {
            rect = r;
            color = c;
        }
    }

    public BrickBreaker() {
        frame = new JFrame("Brick Breaker ");
        frame.setSize(WIDTH, HEIGHT);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null); // Center frame
        frame.add(this);
        frame.addKeyListener(this);
        frame.setVisible(true);

        paddle = new Rectangle(WIDTH / 2 - 50, HEIGHT - 50, 100, 10);
        ball = new Rectangle(WIDTH / 2 - 10, HEIGHT - 70, 20, 20);

        bricks = new ArrayList<>();
        createBricks();

        timer = new Timer(10, this);
        timer.start();
    }

    public void createBricks() {

        bricks.clear();
        int brickWidth = 60;
        int brickHeight = 25;
        int xPadding = 10;
        int yPadding = 10;

        int rows = 5;
        for (int i = 0; i < rows; i++) {
            int cols = (i % 2 == 0) ? 8 : 7;  // Alternate 8 and 7 bricks per row
            int totalRowWidth = cols * brickWidth + (cols - 1) * xPadding;
            int startX = (WIDTH - totalRowWidth) / 2;

            int y = i * (brickHeight + yPadding) + 50;

            for (int j = 0; j < cols; j++) {
                int x = startX + j * (brickWidth + xPadding);
                Color color = new Color(
                        150 + rand.nextInt(100),
                        150 + rand.nextInt(100),
                        150 + rand.nextInt(100)
                );
                bricks.add(new Brick(new Rectangle(x, y, brickWidth, brickHeight), color));
            }
        }
    }

    @Override
    public void paint(Graphics g) {
        g.setColor(Color.black);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setColor(Color.green);
        g.fillRoundRect(paddle.x, paddle.y, paddle.width, paddle.height, 10, 10);

        g.setColor(Color.yellow);
        g.fillOval(ball.x, ball.y, ball.width, ball.height);

        for (Brick b : bricks) {
            g.setColor(b.color);
            g.fillRoundRect(b.rect.x, b.rect.y, b.rect.width, b.rect.height, 8, 8);
            g.setColor(Color.black);
            g.drawRoundRect(b.rect.x, b.rect.y, b.rect.width, b.rect.height, 8, 8);
        }

        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, 10, 20);

        if (win) {
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("Congratulations!", 130, HEIGHT / 2 - 20);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("You cleared all bricks!", 180, HEIGHT / 2 + 10);
            g.drawString("Final Score: " + score, 220, HEIGHT / 2 + 40);
            g.drawString("Press SPACE to Restart", 190, HEIGHT / 2 + 70);
        } else if (gameOver) {
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("Game Over", 200, HEIGHT / 2);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Final Score: " + score, 230, HEIGHT / 2 + 30);
            g.drawString("Press SPACE to Restart", 190, HEIGHT / 2 + 60);
        }

        if (paused) {
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("Paused", 230, HEIGHT / 2);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (started && !gameOver && !paused) {
            //movement
            ball.x += ballXDir;
            ball.y += ballYDir;

            //left right wall
            if (ball.x <= 0 || ball.x >= WIDTH - ball.width) {
                ballXDir = -ballXDir;
            }
            if (ball.y <= 0) {
                ballYDir = -ballYDir;
            }
            if (ball.y >= HEIGHT) {//Main part of the game
                gameOver = true;
                win = false;
            }
            if (ball.intersects(paddle)) {
                ballYDir = -ballYDir;
            }

            for (int i = 0; i < bricks.size(); i++) {
                Brick b = bricks.get(i);
                if (ball.intersects(b.rect)) {
                    bricks.remove(i);
                    score += 10;
                    ballYDir = -ballYDir;
                    break;
                }
            }
            if (bricks.isEmpty()) {
                win = true;
                gameOver = true;
            }
        }
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (!gameOver) {
            if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                if (paddle.x > 0) {
                    paddle.x -= 10;
                }
            }
            if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                if (paddle.x < WIDTH - paddle.width) {
                    paddle.x += 10;
                }
            }
            if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                if (started) {
                    paused = !paused;
                } else {
                    started = true;
                }
            }
        }

        if (gameOver && e.getKeyCode() == KeyEvent.VK_SPACE) {
            // Restart
            score = 0;
            ballXDir = 1;
            ballYDir = -2;
            ball.x = WIDTH / 2 - 10;
            ball.y = HEIGHT - 70;
            paddle.x = WIDTH / 2 - 50;
            createBricks();
            started = false;
            paused = false;
            gameOver = false;
            win = false;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        new BrickBreaker();
    }
}

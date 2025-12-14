import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import java.util.ArrayList;

public class GamePanel extends JPanel implements MouseListener {

    private final int TOTAL_ROUNDS = 10;
    private final int SHAPE_SIZE = 60;
    private final int MIN_DELAY = 1000;
    private final int MAX_DELAY = 3000;

    private GameState gameState = GameState.WAITING;
    private int currentRound = 0;

    private int shapeX;
    private int shapeY;
    private boolean isCircle;

    private long shapeAppearTime;
    private long reactionTime;

    private ArrayList<Long> reactionTimes = new ArrayList<>();

    private Random random = new Random();
    private Timer delayTimer;

    public GamePanel() {
        setBackground(Color.BLACK);
        addMouseListener(this);
        startGame();
    }

    private void startGame() {
        currentRound = 0;
        reactionTimes.clear();
        gameState = GameState.WAITING;
        startNextRound();
    }

    private void startNextRound() {
        if (currentRound >= TOTAL_ROUNDS) {
            gameState = GameState.GAME_OVER;
            repaint();
            return;
        }

        gameState = GameState.WAITING;
        repaint();

        int delay = random.nextInt(MAX_DELAY - MIN_DELAY + 1) + MIN_DELAY;

        delayTimer = new Timer(delay, e -> {
            spawnShapes();
        });
        delayTimer.setRepeats(false);
        delayTimer.start();
    }

    private void spawnShapes() {
        shapes.clear();

        int shapeCount = Math.min(2 + currentRound, 10); // difficulty scaling
        int targetIndex = random.nextInt(shapeCount);

        for (int i = 0; i < shapeCount; i++) {
            Shape s = new Shape();
            s.isCircle = random.nextBoolean();
            s.isTarget = (i == targetIndex);

            s.x = random.nextInt(getWidth() - SHAPE_SIZE);
            s.y = random.nextInt(getHeight() - SHAPE_SIZE);

            shapes.add(s);
        }

        shapeAppearTime = System.nanoTime();
        gameState = GameState.SHOWING_SHAPE;
        repaint();
    }


    private long calculateAverage() {
        long sum = 0;
        for (long time : reactionTimes) {
            sum += time;
        }
        return sum / reactionTimes.size();
    }



    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 24));

        if (gameState == GameState.WAITING) {
            g.drawString("Get Ready...", 320, 300);
        }

        if (gameState == GameState.SHOWING_SHAPE) {
            for (Shape s : shapes) {
                if (s.isTarget) {
                    g.setColor(Color.GREEN);
                } else {
                    g.setColor(Color.RED);
                }

                if (s.isCircle) {
                    g.fillOval(s.x, s.y, SHAPE_SIZE, SHAPE_SIZE);
                } else {
                    g.fillRect(s.x, s.y, SHAPE_SIZE, SHAPE_SIZE);
                }
            }
        }


        if (gameState == GameState.GAME_OVER) {
            g.drawString("Game Over", 330, 260);
            g.drawString("Average Reaction Time: " + calculateAverage() + " ms", 220, 310);
            g.drawString("Rounds Played: " + TOTAL_ROUNDS, 280, 350);
            g.drawString("Click to Restart", 300, 390);
        }


        if (gameState == GameState.SHOWING_RESULT) {
            g.drawString("Reaction Time: " + reactionTime + " ms", 280, 300);
        }

    }


    @Override
    public void mouseClicked(MouseEvent e) {
        if (gameState == GameState.GAME_OVER) {
            startGame();
            repaint();
            return;
        }

        if (gameState != GameState.SHOWING_SHAPE) {
            return;
        }

        int mouseX = e.getX();
        int mouseY = e.getY();

        for (Shape s : shapes) {
            boolean hit = false;

            if (s.isCircle) {
                int centerX = s.x + SHAPE_SIZE / 2;
                int centerY = s.y + SHAPE_SIZE / 2;
                int radius = SHAPE_SIZE / 2;

                int dx = mouseX - centerX;
                int dy = mouseY - centerY;

                hit = (dx * dx + dy * dy) <= (radius * radius);
            } else {
                hit = mouseX >= s.x && mouseX <= s.x + SHAPE_SIZE
                        && mouseY >= s.y && mouseY <= s.y + SHAPE_SIZE;
            }

            if (hit && s.isTarget) {
                long clickTime = System.nanoTime();
                reactionTime = (clickTime - shapeAppearTime) / 1_000_000;
                reactionTimes.add(reactionTime);

                gameState = GameState.SHOWING_RESULT;
                repaint();

                Timer resultTimer = new Timer(1000, ev -> {
                    currentRound++;
                    startNextRound();
                });
                resultTimer.setRepeats(false);
                resultTimer.start();

                return;
            }
        }

    }


    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}

    private class Shape {
        int x, y;
        boolean isCircle;
        boolean isTarget;
    }

    private ArrayList<Shape> shapes = new ArrayList<>();

}

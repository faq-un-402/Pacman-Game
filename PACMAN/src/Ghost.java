import java.awt.Image;
import java.util.Random;

public class Ghost extends Entity {

    private Random random = new Random();

    private char[] directions = {'U', 'D', 'L', 'R'};

    public Ghost(Image image,
                 int x,
                 int y,
                 int width,
                 int height,
                 int speed) {

        super(image, x, y, width, height, speed);

        randomDirection();
    }

    @Override
    public void move() {
        x += velocityX;
        y += velocityY;
    }

    public void randomDirection() {

        char newDirection;

        do {
            newDirection = directions[random.nextInt(4)];
        }
        while (newDirection == direction);

        setDirection(newDirection);
    }

    @Override
    public void setDirection(char direction) {

        this.direction = direction;

        switch (direction) {

            case 'U':
                velocityX = 0;
                velocityY = -speed;
                break;

            case 'D':
                velocityX = 0;
                velocityY = speed;
                break;

            case 'L':
                velocityX = -speed;
                velocityY = 0;
                break;

            case 'R':
                velocityX = speed;
                velocityY = 0;
                break;
        }
    }

    @Override
    public void reset() {

        x = startX;
        y = startY;

        velocityX = 0;
        velocityY = 0;

        randomDirection();
    }
}
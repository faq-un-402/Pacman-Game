import java.awt.Image;

public class Player extends Entity {

    public Player(Image image, int x, int y, int width, int height, int speed)
{

        super(image, x, y, width, height, speed);
}

    @Override
    public void move() {
        x += velocityX;
        y += velocityY;
    }
}
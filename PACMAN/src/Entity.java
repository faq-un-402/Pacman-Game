import java.awt.Image;

public class Entity {
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected Image image;

    protected int startX;
    protected int startY;

    protected char direction = 'U';
    protected int velocityX = 0;
    protected int velocityY = 0;

    protected int speed;

    public Entity(Image image, int x, int y, int width, int height, int speed) {
        this.image = image;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;

        this.startX = x;
        this.startY = y;
    }

    public void move() {
        x += velocityX;
        y += velocityY;
    }

    public void updateVelocity() {
        switch(direction) {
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

    public void setDirection(char direction) {
        this.direction = direction;
        updateVelocity();
    }

    public void reset() {
        x = startX;
        y = startY;
        velocityX = 0;
        velocityY = 0;
    }

    public Image getImage() {
        return image;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
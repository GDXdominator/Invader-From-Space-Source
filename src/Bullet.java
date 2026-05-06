public class Bullet {
    int x, y, speed, size;
    public Bullet(int x, int y, int size, int speed) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.speed = speed;
    }

    public void shoot() {
        y += speed;
    }

    public void setOffScreen() {
        y = 1000;
    }
}
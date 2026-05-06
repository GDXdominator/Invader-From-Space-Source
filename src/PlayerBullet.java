public class PlayerBullet {
    int x, y, speed = 25, size;
    public PlayerBullet(int x, int y, int size) {
        this.x = x;
        this.y = y;
        this.size = size;
    }

    public void shoot() {
        y -= speed;
    }

    public void setOffScreen() {
        y = -1000;
    }
}
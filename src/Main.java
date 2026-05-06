import ddf.minim.AudioPlayer;
import ddf.minim.Minim;
import processing.core.PApplet;
import processing.core.PImage;


import javax.swing.*;
import java.util.ArrayList;


public class Main extends PApplet {
    int plrX, plrY, plrSpeed, plrSize, lives, deathTimer, plrBulletSize;
    Boolean w, a, s, d;
    int bossX, bossY, bossSpeed, bossSize, bulletSize, bulletSpeed, firingTimer, firingRate, attackNum, attackTimer, attackRepeats;
    double bossHealth;
    int explosionSlowDown; // how much to slow down the explosion gif by
    PImage bg, plrSprite, bossSprite, bulletSprite, plrBulletSprite;

    ArrayList<Bullet> bullets;
    ArrayList<PlayerBullet> playerBullets;
    ArrayList<PImage> explosionFrames;
    Minim loader;
    AudioPlayer plrFire, plrHit, bossFire, bossHit, explosion, burst, rain;

    public void settings() {
        size(700, 800);
    }
    public void setup(){
        bossSize = 100;
        bossX = width/2;
        bossY = bossSize/2;
        bossSpeed = 10;
        bossHealth = 100;
        firingRate = 10;
        firingTimer = firingRate;
        attackNum = 0;
        attackRepeats = 5;
        attackTimer = 0;
        bullets = new ArrayList<>();
        bulletSize = 25;

        plrSize = 25;
        plrX = width/2;
        plrY = height - plrSize/2;
        plrSpeed = 8;
        lives = 10;
        explosionSlowDown = 3;
        deathTimer = 17 * explosionSlowDown;
        playerBullets = new ArrayList<>();
        plrBulletSize = 25;

        w = a = s = d = false;
        explosionFrames = new ArrayList<>();
        for (int i = 1; i <= 17; i++) { // makes multiple of the same frame to slow down gif
            for (int j = 0; j < explosionSlowDown; j++) {
                explosionFrames.add(loadImage("f" + i + ".gif"));
            }
        }
        bg = loadImage("bg.png");
        bg.resize(width, height);
        plrSprite = loadImage("Player.PNG");
        plrSprite.resize(plrSize, plrSize);
        bossSprite = loadImage("Boss.PNG");
        bossSprite.resize(bossSize, bossSize);
        bulletSprite = loadImage("BossBullet.PNG");
        bulletSprite.resize(bulletSize, bulletSize);
        plrBulletSprite = loadImage("PlayerBullet.PNG");
        plrBulletSprite.resize(plrBulletSize, plrBulletSize);

        loader = new Minim(this);
        plrFire = loader.loadFile("PlayerFire.mp3");
        plrHit = loader.loadFile("PlayerHit.mp3");
        bossFire = loader.loadFile("BossFire.wav");
        bossHit = loader.loadFile("BossHit.mp3");
        explosion = loader.loadFile("Explosion.mp3");
        burst = loader.loadFile("Burst.wav");
        rain = loader.loadFile("Rain.wav");

        plrFire.setGain(-12);
        plrHit.setGain(-7);
        bossFire.setGain(-8);
        bossHit.setGain(-20);
        explosion.setGain(-5);
        burst.setGain(-5);
        rain.setGain(-9);

        text("WASD to move\nR to restart\nSpace to shoot", (float) width /2, (float) height /3);

        String[] buttons = {"Normal", "Hard", "Harder"};
        int choice = JOptionPane.showOptionDialog(null, "Select difficulty:", "Invader From Space", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, buttons, null);
        bulletSpeed = 15 + choice * 5;
    }
    public void draw(){
        background(bg);
        skinnedCircle(bossX, bossY, bossSize, bossSprite);
        skinnedCircle(plrX, plrY, plrSize, plrSprite);

        if (lives > 0 && bossHealth > 0) {
            // plr
            if (w && plrY - plrSize / 2 > 0) {
                plrY -= plrSpeed;
            }
            if (a && plrX - plrSize / 2 > 0) {
                plrX -= plrSpeed;
            }
            if (s && plrY + plrSize / 2 < height) {
                plrY += plrSpeed;
            }
            if (d && plrX + plrSize / 2 < width) {
                plrX += plrSpeed;
            }

            // boss
            chooseAttack();
            bossX += bossSpeed;
            if (bossX - bossSize / 2 < 0) {
                bossX = bossSize/2;
                bossSpeed = -bossSpeed;
            }
            if (bossX + bossSize / 2 > width) {
                bossX = width - bossSize/2;
                bossSpeed = -bossSpeed;
            }
            if (dis(plrX, plrY, bossX, bossY) <= (double) bossSize / 2) {
                lives--;
            }

            // boss bullets
            for (Bullet bullet : bullets) {
                if (bullet.y - bulletSize/2 < height) {
                    skinnedCircle(bullet.x, bullet.y, bullet.size, bulletSprite);
                    bullet.shoot();
                    if (dis(plrX, plrY, bullet.x, bullet.y) <= (double) plrSize / 2) {
                        fill(255, 0, 0);
                        ellipse(plrX, plrY, plrSize, plrSize);
                        lives--;
                        bullet.setOffScreen();
                        plrHit.play();
                        plrHit.rewind();
                    }
                }
            }

            // player bullets
            for (PlayerBullet plrBullet : playerBullets) {
                if (plrBullet.y + 25/2 > 0) {
                    skinnedCircle(plrBullet.x, plrBullet.y, plrBullet.size, plrBulletSprite);
                    plrBullet.shoot();
                    if (dis(bossX, bossY, plrBullet.x, plrBullet.y) <= (double) bossSize / 2) {
                        fill(0, 0, 0);
                        ellipse(bossX, bossY, bossSize, bossSize);
                        double dmg = (double) 1 / (plrY - bossY) * 400;
                        if (dmg > 5) {
                            dmg = 5;
                        }
                        bossHealth -= dmg;
                        plrBullet.setOffScreen();
                        bossHit.play();
                        bossHit.rewind();
                    }
                }
            }

            fill(255);
            textSize(15);
            textAlign(LEFT, BOTTOM);
            text("Health: " + lives, 0, height);
            textAlign(RIGHT, BOTTOM);
            text("Boss: " + (int) (bossHealth), width-15, height);
        } else {
            if (lives <= 0) {
                if (deathTimer <= 0) {
                    screenMessage(color(255,0,0), "Game over\n'r' to restart");
                } else {
                    fill(0, 0, 0);
                    ellipse(plrX, plrY, plrSize, plrSize);
                    explode(plrX, plrY);
                    deathTimer--;
                }
            } else {
                if (deathTimer <= 0) {
                    textSize(15);
                    screenMessage(color(0,255,0), "And so, the universe was saved\nthanks to you. You win :D");
                } else {
                    fill(0, 0, 0);
                    ellipse(bossX, bossY, bossSize, bossSize);
                    explode(bossX, bossY);
                    fill(255);
                    text("NOOOOO!!!!!!", bossX + (float) bossSize /2, bossY);
                    deathTimer--;
                }
            }
        }
    }

    public void keyPressed() {
        if (key == 'w') {w = true;}
        if (key == 'a') {a = true;}
        if (key == 's') {s = true;}
        if (key == 'd') {d = true;}
        if (key == 'r') {setup();}
    }

    public void mousePressed() {
        PlayerBullet plrBullet = new PlayerBullet(plrX, plrY - plrSize / 2, plrBulletSize);
        playerBullets.add(plrBullet);
        plrFire.play();
        plrFire.rewind();
    }

    public void keyReleased() {
        if (key == 'w') {w = false;}
        if (key == 'a') {a = false;}
        if (key == 's') {s = false;}
        if (key == 'd') {d = false;}
    }

    public void chooseAttack() {
        if (firingTimer >= firingRate) {
            firingTimer = 0;
            fill(200,200,0);

            if (attackTimer >= attackRepeats) {
                attackNum = (int) (Math.random()*5+1);
                attackTimer = 0;
            } else {
                attackTimer++;
            }

            int rng = (int) (Math.random()*3+1);
            if (rng == 3 && attackNum < 4) {
                bossSpeed = -bossSpeed;
            }

            if (attackNum == 1) { // standard shoot
                firingRate = 7;
                Bullet bullet = new Bullet(bossX, bossY + bossSize / 2, bulletSize, bulletSpeed);
                bullets.add(bullet);
                bossFire.play();
                bossFire.rewind();
            } else if (attackNum == 2) { // spray
                firingRate = 3;
                Bullet leftB = new Bullet(bossX - bossSize, bossY + bossSize / 2, bulletSize, bulletSpeed);
                Bullet rightB = new Bullet(bossX + bossSize, bossY + bossSize / 2, bulletSize, bulletSpeed);
                ellipse(leftB.x, leftB.y, leftB.size, leftB.size);
                ellipse(rightB.x, rightB.y, rightB.size, rightB.size);
                bullets.add(leftB);
                bullets.add(rightB);
                bossFire.play();
                bossFire.rewind();
            } else if (attackNum == 3) { // make it rain
                firingRate = 10;
                for (int i = 0; i < 2; i++) {
                    Bullet bullet = new Bullet((int) (Math.random() * width), (int) (Math.random() * -50 + 0), bulletSize, bulletSpeed);
                    bullets.add(bullet);
                }
                if (!rain.isPlaying()) {
                    rain.play();
                    rain.rewind();
                }
            } else if (attackNum == 4) { // burst
                firingRate = 20;
                for (int i = -1; i < 2; i++) {
                    Bullet bullet = new Bullet(bossX - (bulletSize * i), bossY + bossSize / 2 - Math.abs(25 * i), bulletSize, bulletSpeed);
                    bullets.add(bullet);
                }
                burst.play();
                burst.rewind();
            }
        } else {
            firingTimer++;
        }
    }

    public void screenMessage(int textColor, String text) {
        background(0);
        fill(textColor);
        textSize(25);
        textAlign(CENTER, CENTER);
        text(text, (float) width /2, (float) height/2);
    }

    public void explode(int x, int y) {
        image(explosionFrames.get(frameCount % (17 * explosionSlowDown)), x - (float) explosionFrames.get(1).width / 2, y - (float) explosionFrames.get(1).height / 2);
        explosion.play();
    }

    public static double dis(int x1, int y1, int x2, int y2) {
        int xDis = x2 - x1;
        int yDis = y2 - y1;
        return Math.sqrt(xDis*xDis + yDis*yDis);
    }

    public void skinnedCircle(int x, int y, int size, PImage img) {
        fill(0);
        ellipse(x, y, size, size);
        image(img, x - (float) img.width /2, y - (float) img.width /2);
    }

    public static void main(String[] args) {
        PApplet.main("Main");
    }
}
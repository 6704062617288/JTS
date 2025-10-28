import java.awt.*;
import javax.swing.*;

class Player extends Entity {
    static final int SPEED = 3;
    static final double JUMP_VELOCITY = 12.7;
    static final int BOUNCE_VELOCITY = 9;
    static final double GRAVITY = 0.6;
    static final double FRICTION = 0.8;

    boolean left, right, onGround;
    int hp = 3;
    int score = 0;
    boolean invincible = false;
    int invFrames = 0;
    
    int lastY;         
    double lastVy;     
    int stompGrace = 0; 

    // --- Sprites ---  
    private Image imgIdle, imgJump;
    private Image imgRunR1, imgRunR2; // วิ่งขวา
    private Image imgRunL1, imgRunL2; // วิ่งซ้าย
    boolean facingRight = true;
    private int animTick = 0;

    public Player(int spawnX, int spawnY) {
        this.x = spawnX; this.y = spawnY;
        this.w = 48; this.h = 64;

        // ภาพหลัก: ยืน/กระโดด
        imgIdle  = new ImageIcon("idle.png").getImage();
        imgJump  = new ImageIcon("jump.png").getImage();
        // แอนิเมชันวิ่ง ซ้าย-ขวา (ผู้ใช้ให้ไฟล์มาแล้ว)
        imgRunR1 = new ImageIcon("run_right1.png").getImage();
        imgRunR2 = new ImageIcon("run_right2.png").getImage();
        imgRunL1 = new ImageIcon("run_left1.png").getImage();
        imgRunL2 = new ImageIcon("run_left2.png").getImage();
    }

    void tryJump() { if (onGround) { vy = -JUMP_VELOCITY; onGround = false; } }

    void takeHit() {
        if (invincible) return;
        // ลด HP แบบ clamp ไม่ให้ติดลบ
        hp = Math.max(0, hp - 1);
        invincible = true; invFrames = 60;
    }

    @Override
    void update(Level lvl) {
        lastY = y;
        lastVy = vy;
        if (left && !right) { vx = -SPEED; facingRight = false; }
        else if (right && !left) { vx = SPEED; facingRight = true; }
        else vx *= FRICTION;

        vy += GRAVITY;
        if (vy > 0) vy += GRAVITY * 0.2;
        int nextX = (int)Math.round(x + vx);
        Rectangle futureX = new Rectangle(nextX, y, w, h);
        if (lvl.collidesSolid(futureX)) {
            int step = vx > 0 ? 1 : -1;
            while (!lvl.collidesSolid(new Rectangle(x + step, y, w, h))) x += step;
            vx = 0;
        } else x = nextX;

        int nextY = (int)Math.round(y + vy);
        Rectangle futureY = new Rectangle(x, nextY, w, h);
        onGround = false;
        if (lvl.collidesSolid(futureY)) {
            int step = vy > 0 ? 1 : -1;
            while (!lvl.collidesSolid(new Rectangle(x, y + step, w, h))) y += step;
            if (vy > 0) { onGround = true; }
            vy = 0;
        } else y = nextY;

        x = Math.max(0, Math.min(x, lvl.pixelWidth() - w));
        //y = Math.min(y, lvl.pixelHeight() - h);
        if (invincible && --invFrames <= 0) invincible = false;
        if (stompGrace > 0) stompGrace--;
        animTick = (animTick + 1) % 60; // ปรับความเร็วสลับเฟรมตาม Timer
    }

    @Override
    void draw(Graphics2D g) {
        // fallback ถ้าภาพโหลดไม่ได้
        if (imgIdle == null || imgJump == null || imgRunR1 == null || imgRunR2 == null || imgRunL1 == null || imgRunL2 == null) {
            if (invincible && (invFrames / 5) % 2 == 0) return;
            g.setColor(new Color(230, 60, 70));
            g.fillRect(x, y, w, h);
            return;
        }

        Image current;
        if (!onGround) current = imgJump;
        else if (Math.abs(vx) > 0.8) {
            boolean frameA = (animTick / 8) % 2 == 0; // สลับทุก ~8 ทิก
            if (facingRight) current = frameA ? imgRunR1 : imgRunR2;
            else current = frameA ? imgRunL1 : imgRunL2;
        } else current = imgIdle;

        if (invincible && (invFrames / 5) % 2 == 0) return; // flicker i-frames
        g.drawImage(current, x, y, w, h, null);
    }
    int prevBottom() { 
        return lastY + h; 
    }
}

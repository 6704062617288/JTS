import java.awt.*;
import javax.swing.*;

class Enemy extends Entity {
    int hp = 2; boolean alive = true; int leftBound, rightBound;
    private Image sprite; // slime sprite

    public Enemy(int x, int y, int leftBound, int rightBound) {
        this.x = x; this.y = y; this.w = 40; this.h = 32; // ปรับขนาดให้พอดีกับสไลม์
        this.leftBound = leftBound; this.rightBound = rightBound;
        this.vx = 1.5; this.vy = 0;
        // โหลดสไปรต์สไลม์
        try { sprite = new ImageIcon("slime.png").getImage(); } catch (Exception e) { sprite = null; }
    }

    void hit(int dmg) { hp -= dmg; if (hp <= 0) alive = false; }

    @Override
    void update(Level lvl) {
        // แรงโน้มถ่วง
        vy += Player.GRAVITY;

        // 1) ตั้งเขตลาดตระเวน (ถ้าเลยขอบ ให้หันกลับ)
        if (x <= leftBound)  vx = Math.abs(vx);
        if (x + w >= rightBound) vx = -Math.abs(vx);

        // 2) ป้องกัน "ตกหลุม" — เช็คพื้นข้างหน้าก่อนก้าว
        // จุดตรวจ: หน้าปลายเท้าเล็กน้อย (1px) ใต้เท้า (h+2)
        int frontX = (int) ((vx >= 0) ? x + w : x - 1);
        int footY  = y + h + 2;

        int colAhead = Math.max(0, Math.min(lvl.cols() - 1, frontX / lvl.tileSize));
        int rowBelow = Math.max(0, Math.min(lvl.rows() - 1, footY  / lvl.tileSize));

        // ถ้าข้างหน้า "ไม่มีพื้นตัน" ให้หันกลับ (กันตกหลุม)
        if (!lvl.isSolidAt(colAhead, rowBelow)) {
            vx = -vx;
            // ขยับถอยออกนิดหน่อยกันค้างขอบ
            x += (vx >= 0 ? 2 : -2);
        }

        // 3) ลองก้าวแนวนอน (กันติดกำแพง: ถ้าชน ผันทิศ + ขยับ 1px ออก)
        int nextX = (int)Math.round(x + vx);
        Rectangle futureX = new Rectangle(nextX, y, w, h);
        if (lvl.collidesSolid(futureX)) {
            vx = -vx;                             // ผันทิศทันที
            x += (vx >= 0 ? 1 : -1);              // nudge ออก 1px กันค้าง
        } else {
            x = nextX;
        }

        // 4) แนวตั้งตามแรงโน้มถ่วง/พื้น
        int nextY = (int)Math.round(y + vy);
        Rectangle futureY = new Rectangle(x, nextY, w, h);
        if (lvl.collidesSolid(futureY)) {
            int step = vy > 0 ? 1 : -1;
            while (!lvl.collidesSolid(new Rectangle(x, y + step, w, h))) y += step;
            vy = 0;
        } else {
            y = nextY;
        }
    }


    @Override
    void draw(Graphics2D g) {
        if (sprite != null) {
            g.drawImage(sprite, x, y, w, h, null);
        } else {
            g.setColor(new Color(70, 200, 120));
            g.fillRoundRect(x, y, w, h, 12, 12);
        }
        // HP pips ด้านบน
        g.setColor(Color.RED);
        for (int i=0;i<hp;i++) g.fillRect(x + 6 + i*10, y - 6, 8, 4);
    }
}

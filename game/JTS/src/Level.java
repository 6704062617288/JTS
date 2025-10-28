// ------------------------------
// File: Level.java
// ------------------------------
import java.awt.*;
import java.util.*;
import javax.swing.*;

class Level {
    // map: '1' = พื้นตัน, 'P' = ท่อ (ตัน), 'X' = กับดักหนาม, 'G' = จุดเข้าเส้นชัย, '.' = ว่าง
    final String[] map;
    final java.util.List<Enemy> enemies = new ArrayList<>();
    final java.util.List<Coin>  coins   = new ArrayList<>();
    final Rectangle flag;              // พื้นที่ตรวจชนธง (ใช้ใน GamePanel)
    final int tileSize = 32;

    private final int spawnX, spawnY;

    // รูปภาพไทล์
    private Image blockImg, goalImg, pipeImg;

    Level(String[] map, java.util.List<Enemy> enemies, java.util.List<Coin> coins,
          Rectangle flag, int spawnX, int spawnY) {
        // --- normalize ความยาวแถวให้เท่ากัน (กันค้าง) ---
        int maxLen = 0;
        for (String s : map) if (s != null) maxLen = Math.max(maxLen, s.length());
        for (int i = 0; i < map.length; i++) {
            if (map[i] == null) map[i] = "";
            StringBuilder sb = new StringBuilder(map[i]);
            while (sb.length() < maxLen) sb.append('.');
            map[i] = sb.toString();
        }
        // --------------------------------------------------
        this.map = map;
        this.enemies.addAll(enemies);
        this.coins.addAll(coins);
        this.flag = flag;
        this.spawnX = spawnX;
        this.spawnY = spawnY;

        try { blockImg = new ImageIcon("block.png").getImage(); } catch (Exception e) { blockImg = null; }
        try { goalImg  = new ImageIcon("flag.png").getImage();  } catch (Exception e) { goalImg  = null; }
        try { pipeImg  = new ImageIcon("sewer.png").getImage(); } catch (Exception e) { pipeImg  = null; }
    }

    int getSpawnX() { return spawnX; }
    int getSpawnY() { return spawnY; }

    int rows()       { return map.length; }
    int cols()       { return map[0].length(); }
    int pixelWidth() { return cols() * tileSize; }
    int pixelHeight(){ return rows() * tileSize; }

    boolean isSolidAt(int col, int row) {
        if (row < 0 || row >= rows() || col < 0 || col >= cols()) return true; // ขอบแผนที่ให้เป็นตัน
        char c = map[row].charAt(col);
        return c == '1' || c == 'P';  // ท่อถือเป็นบล็อกตันด้วย
    }

    boolean isTrapAt(int col, int row) {
        if (row < 0 || row >= rows() || col < 0 || col >= cols()) return false;
        return map[row].charAt(col) == 'X';
    }

    boolean collidesSolid(Rectangle r) {
        int minCol = Math.max(0, r.x / tileSize);
        int maxCol = Math.min(cols() - 1, (r.x + r.width  - 1) / tileSize);
        int minRow = Math.max(0, r.y / tileSize);
        int maxRow = Math.min(rows() - 1, (r.y + r.height - 1) / tileSize);
        for (int row = minRow; row <= maxRow; row++)
            for (int col = minCol; col <= maxCol; col++)
                if (isSolidAt(col, row)) return true;
        return false;
    }

    boolean isOnTrap(Rectangle r) {
        int minCol = Math.max(0, r.x / tileSize);
        int maxCol = Math.min(cols() - 1, (r.x + r.width  - 1) / tileSize);
        int maxRow = Math.min(rows() - 1, (r.y + r.height - 1) / tileSize);
        for (int row = Math.max(0, (r.y + r.height - 4) / tileSize); row <= maxRow; row++)
            for (int col = minCol; col <= maxCol; col++)
                if (isTrapAt(col, row)) return true;
        return false;
    }

    void draw(Graphics2D g) {
        for (int row = 0; row < rows(); row++) {
            for (int col = 0; col < cols(); col++) {
                int x = col * tileSize;
                int y = row * tileSize;
                char c = map[row].charAt(col);

                switch (c) {
                    case '1': // พื้นบล็อก
                        if (blockImg != null) g.drawImage(blockImg, x, y, tileSize, tileSize, null);
                        else {
                            g.setColor(new Color(160,120,90));
                            g.fillRect(x, y, tileSize, tileSize);
                            g.setColor(new Color(120,80,50));
                            g.drawRect(x, y, tileSize, tileSize);
                        }
                        break;

                    case 'P': { // ท่อ (เต็ม 2 tile)
                        if (pipeImg != null) g.drawImage(pipeImg, x, y, tileSize, tileSize, null);
                        else { 
                            g.setColor(new Color(0,160,80)); g.fillRect(x,y,tileSize,tileSize); 
                        }
                        break;
                    }

                    case 'O': { // ปากท่อ (ไม่ตัน)
                        int H = tileSize * 2, oy = y - (H - tileSize);
                        if (pipeImg != null) g.drawImage(pipeImg, x, oy, tileSize, H, null);
                        if (pipeImg != null) g.drawImage(pipeImg, x, oy, tileSize, H, null);
                        break;
                    }

                    case 'X': // หนาม
                        g.setColor(new Color(200,40,40));
                        int spikes = 4, w = tileSize / spikes;
                        for (int i=0;i<spikes;i++) {
                            Polygon p = new Polygon();
                            p.addPoint(x + i*w,       y + tileSize);
                            p.addPoint(x + i*w + w/2, y + tileSize - 18);
                            p.addPoint(x + (i+1)*w,   y + tileSize);
                            g.fillPolygon(p);
                        }
                        break;

                    case 'G': { // ธงเส้นชัย (ใหญ่ขึ้น)
                        int W = tileSize * 4;       // กว้าง 2 ไทล์
                        int H = tileSize * 4;       // สูง 3 ไทล์
                        int ox = x - tileSize/2;    // ขยับให้ฐานเกาะที่ช่อง G
                        int oy = y - (H - tileSize);
                        if (goalImg != null) g.drawImage(goalImg, ox, oy, W, H, null);
                        else {
                            g.setColor(new Color(20,160,60));
                            g.fillRect(x, y, tileSize, tileSize);
                        }
                        break;
                    }

                }
            }
        }
        // (ลบการวาดเสาธงจำลองเดิมออกแล้ว)
    }
}

// ------------------------------
// File: LevelPresets.java
// ------------------------------
import java.awt.*;
import java.util.*;

class LevelPresets {

    // ---------- LEVEL 1 ----------
    public static Level level1() {
        String[] map = new String[]{
            "................................................",
            "................................................",
            "................................................",
            "...........................C....................",
            "..............11......C.........................",
            "......................111....C..................",
            ".....C...11111................1........E........",
            "....................XX.........................E",
            "1111111.XXXXXXX.111111111111.....E.....E....G..",
            "111111111111111111111111111111111111111111111111"
        };
        padTo48(map);

        java.util.List<Enemy> enemies = new ArrayList<>();
        // เพิ่ม patrol ยาวขึ้นสำหรับบางตัว (โหดขึ้นเล็กน้อย)
        enemies.add(new Enemy(32*20, 32*6, 32*15, 32*25));
        enemies.add(new Enemy(32*32, 32*6, 32*26, 32*38));

        java.util.List<Coin> coins = new ArrayList<>();
        coins.add(new Coin(32*30, 32*3));
        coins.add(new Coin(32*14, 32*2));
        coins.add(new Coin(32*5,  32*7));
        coins.add(new Coin(32*18, 32*4));

        Rectangle flag = new Rectangle(32*46, 32*8, 16, 32);
        int spawnX = 32*2, spawnY = 32*0;

        map = bakeSpecials(map, enemies); // จะดรอปศัตรูลงพื้นอัตโนมัติ
        return new Level(map, enemies, coins, flag, spawnX, spawnY);
    }

    // ---------- LEVEL 2 (ตามเลย์เอาต์ที่ให้มา, เอาหนามหน้าหลุมออก, กันมอนซ้อน) ----------
    public static Level level2() {
        String[] map = new String[]{
            "................................................",
            "................................................",
            "......111.....C........111......................",
            "..................................C.........C...",
            "....XX...........C.....XXXX.............E.....G.",
            "1111111111..E..........111111111111111111111111",
            "111111111111111111111111111111111111111111111111"
        };
        padTo48(map);

        int bottom = map.length - 1;
        // หลุม 2 จุด (ไม่มีหนามหน้าหลุมตามคำขอ)
        placeRect(map, bottom, 18, bottom, 21, '.'); // หลุม 1
        placeRect(map, bottom, 32, bottom, 35, '.'); // หลุม 2

        java.util.List<Enemy> enemies = new ArrayList<>();
        // (ปล่อยให้ 'E' ในแผนที่ถูก bake เป็นศัตรูอัตโนมัติ)
        // เสริมมอนพิเศษให้กระจายตัว ไม่ชนกันง่าย
        enemies.add(new Enemy(32*12, 32*3, 32*8,  32*18));
        enemies.add(new Enemy(32*40, 32*4, 32*36, 32*46));

        Rectangle flag = new Rectangle(32*47, 32*4, 16, 32);
        int spawnX = 32*2, spawnY = 32*0;

        map = bakeSpecials(map, enemies);

        // กัน "มอนซ้อนกัน" แบบเบา ๆ หลัง bake (เลื่อนตัวหลังออกห่างเล็กน้อย)
        deOverlapEnemies(enemies);

        java.util.List<Coin> coins = new ArrayList<>();
        coins.add(new Coin(32*8,  32*1));
        coins.add(new Coin(32*12, 32*1));
        coins.add(new Coin(32*25, 32*1));
        coins.add(new Coin(32*33, 32*1)); // เหยื่อล่อเหนือหลุม

        return new Level(map, enemies, coins, flag, spawnX, spawnY);
    }

    public static Level level3() {
        String[] map = new String[]{
            "................................................",
            "......C....C....C....C....C....C....C....C......",
            "....111..XXXX..111..XXXX..111..XXXX..111..XXXX..",
            "...........E.........E.........E.........E......",
            "E.............E.............E.............E.....",
            "111111111111111111111111111111111111111111111111",
            "111111111111111111111111111111111111111111111111"
        };
        padTo48(map);

        int bottom = map.length - 1;
        placeRect(map, bottom,  8, bottom, 11, '.');
        placeRect(map, bottom, 20, bottom, 24, '.');
        placeRect(map, bottom, 34, bottom, 38, '.');

        // --- ปากท่อจบเกม ---
        // วางลำท่อ (ตัน) ที่แถวล่างสุด และปากท่อ 'O' ที่แถวเหนือขึ้นไป
        // เลือกคอลัมน์ 46 (ปรับได้ตามใจ)
        placeRect(map, bottom,   46, bottom,   46, 'P'); // ล่าง = ลำท่อ
        placeRect(map, bottom-1, 46, bottom-1, 46, 'O'); // บน = ปากท่อ (ไม่ตัน)

        java.util.List<Enemy> enemies = new ArrayList<>();
        enemies.add(new Enemy(32*2,  32*4, 32*1,  32*8));
        enemies.add(new Enemy(32*10, 32*3, 32*8,  32*16));
        enemies.add(new Enemy(32*18, 32*3, 32*16, 32*24));
        enemies.add(new Enemy(32*26, 32*4, 32*24, 32*32));
        enemies.add(new Enemy(32*34, 32*4, 32*30, 32*40));
        enemies.add(new Enemy(32*42, 32*4, 32*38, 32*46));

        java.util.List<Coin> coins = new ArrayList<>();
        for (int i=0;i<8;i++) coins.add(new Coin(32*(2 + i*6), 32*1));

        // goal = พื้นที่ “ปากท่อ” ให้ชนแล้วผ่านด่าน
        Rectangle flag = new Rectangle(32*46, 32*(bottom-1), 20, 28);
        int spawnX = 32*2, spawnY = 32*0;

        map = bakeSpecials(map, enemies);
        return new Level(map, enemies, coins, flag, spawnX, spawnY);
    }


    // ---------- Helpers ----------
    private static void padTo48(String[] map) {
        for (int i = 0; i < map.length; i++) {
            StringBuilder sb = new StringBuilder(map[i] == null ? "" : map[i]);
            while (sb.length() < 48) sb.append('.');
            if (sb.length() > 48) sb.setLength(48);
            map[i] = sb.toString();
        }
    }

    private static void placeRect(String[] map, int r1, int c1, int r2, int c2, char ch) {
        int rr1 = Math.max(0, Math.min(r1, r2));
        int rr2 = Math.min(map.length - 1, Math.max(r1, r2));
        int cc1 = Math.max(0, Math.min(c1, c2));
        int cc2 = Math.min(47, Math.max(c1, c2));
        for (int r = rr1; r <= rr2; r++) {
            StringBuilder row = new StringBuilder(map[r]);
            for (int c = cc1; c <= cc2; c++) row.setCharAt(c, ch);
            map[r] = row.toString();
        }
    }

    // กันศัตรูเกิดซ้อนกัน: ถ้าเกิดตำแหน่งใกล้กันมาก ให้เลื่อนตัวหลังออกไปเล็กน้อย
    private static void deOverlapEnemies(java.util.List<Enemy> enemies) {
        for (int i = 0; i < enemies.size(); i++) {
            Enemy a = enemies.get(i);
            for (int j = i + 1; j < enemies.size(); j++) {
                Enemy b = enemies.get(j);
                if (Math.abs(a.x - b.x) < 24 && Math.abs(a.y - b.y) < 16) {
                    b.x += 16;
                    b.leftBound += 16;
                    b.rightBound += 16;
                }
            }
        }
    }

    // วางศัตรูจากตัวอักษร 'E'
    //  - ดรอปลงบนพื้นจริง (สแกนลงจนกว่าจะเจอบล็อกตัน) => แก้เคส "มอนลอย"
    //  - เคลียร์ 'E' ออก
    private static String[] bakeSpecials(String[] map, java.util.List<Enemy> enemies) {
        String[] out = new String[map.length];
        for (int r = 0; r < map.length; r++) {
            StringBuilder sb = new StringBuilder(map[r]);
            for (int c = 0; c < map[r].length(); c++) {
                char ch = sb.charAt(c);
                if (ch == 'E') {
                    // หาแถวพื้นจริงด้านล่างสุดใกล้ ๆ (scan ลง)
                    int groundRow = r;
                    while (groundRow + 1 < map.length && map[groundRow + 1].charAt(c) == '.') {
                        groundRow++;
                    }
                    // ให้แถวถัดลงไปเป็นพื้น ถ้ายังว่างอยู่
                    if (groundRow + 1 < map.length) {
                        StringBuilder below = new StringBuilder(map[groundRow + 1]);
                        if (below.charAt(c) == '.') below.setCharAt(c, '1');
                        map[groundRow + 1] = below.toString();
                    }
                    int px = c * 32;
                    int py = groundRow * 32 - 32; // วางบนแถวว่างเหนือพื้น
                    // สร้างศัตรูพร้อมช่วงลาดตระเวน ±4 ช่องรอบคอลัมน์ c
                    enemies.add(new Enemy(px, py, Math.max(0, (c - 4)) * 32, Math.min(sb.length(), (c + 4)) * 32));
                    sb.setCharAt(c, '.'); // ลบ 'E'
                }
            }
            out[r] = sb.toString();
        }
        return out;
    }
}






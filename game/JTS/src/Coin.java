import java.awt.*;

class Coin {
    int x, y; static final int R = 8;
    Rectangle getBounds() { return new Rectangle(x - R, y - R, R*2, R*2); }
    Coin(int x, int y) { this.x = x; this.y = y; }
    void draw(Graphics2D g) {
        g.setColor(new Color(255, 210, 60));
        g.fillOval(x - R, y - R, R*2, R*2);
        g.setColor(Color.ORANGE);
        g.drawOval(x - R, y - R, R*2, R*2);
    }
}
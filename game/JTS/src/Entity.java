import java.awt.*;

abstract class Entity {
    int x, y; int w, h; double vx = 0, vy = 0;
    Rectangle getBounds() { return new Rectangle(x, y, w, h); }
    int bottom() { return y + h; }
    abstract void update(Level level);
    abstract void draw(Graphics2D g);
}
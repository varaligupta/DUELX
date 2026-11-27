
package com.duelx.game;

import java.awt.Rectangle;

public class Ball {

    private int x;
    private int y;
    private final int size;

    private int dx;
    private int dy;

    public Ball(int x, int y, int size) {
        this.x = x;
        this.y = y;
        this.size = size;

        this.dx = 5;
        this.dy = 4;
    }

    public void move() {
        x += dx;
        y += dy;
    }

    public void bounceVertical() {
        dy = -dy;
    }

    public void bounceHorizontal() {
        dx = -dx;
    }

    public void reset(int startX, int startY, int direction) {
        x = startX;
        y = startY;
        dx = 5 * direction;
        dy = 4;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getSize() {
        return size;
    }

    public int getDX() {
        return dx;
    }

    public int getDY() {
        return dy;
    }
}

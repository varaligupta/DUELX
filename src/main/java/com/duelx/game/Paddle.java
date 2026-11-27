
package com.duelx.game;

import java.awt.Rectangle;

public class Paddle {

    private int x;
    private int y;
    private final int width;
    private final int height;
    private final int speed;

    public Paddle(int x, int y, int width, int height, int speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
    }

    public void moveUp() {
        y -= speed;

        if (y < 0) {
            y = 0;
        }
    }

    public void moveDown(int panelHeight) {
        y += speed;

        if (y + height > panelHeight) {
            y = panelHeight - height;
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setY(int y) {
        this.y = y;
    }
}

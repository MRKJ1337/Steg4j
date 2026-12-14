package org.example;

public class PixelPosition implements Comparable<PixelPosition> 
{
    final public int x;
    final public int y;
    final public Pixel pixel;

    PixelPosition(Pixel pixel, int x, int y) {
        this.pixel = pixel;
        this.x = x;
        this.y = y;
    }

    @Override
    public int compareTo(PixelPosition o) {
        if(this.y == o.y) {
            return this.x - o.x;
        }

        return this.y - o.y;
    }
}

package org.example;

import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import javax.swing.*;
import java.io.*;
import java.util.*;

public class EnhancedImage {
    final public BufferedImage image;
    final private Pixel[][] pixels;
    final public int width;
    final public int height;
    final private ArrayList<PixelPosition> changedPixels;

    private int cursorX;
    private int cursorY;

    EnhancedImage(String imagePath) throws IOException {
        this(ImageIO.read(new File(imagePath)));
    }

    EnhancedImage(BufferedImage image) {
        this.image = image;
        this.width = this.image.getWidth();
        this.height = this.image.getHeight();
        this.changedPixels = new ArrayList<>();

        byte[] pixels = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
        boolean hasAlphaChannel = image.getAlphaRaster() != null;

        this.pixels = new Pixel[height][width];
        // TODO: Check why .png files does not fall into this branch
        if (hasAlphaChannel) {
            final int pixelLength = 4;
            for (int pixel = 0, row = 0, col = 0; pixel + 3 < pixels.length; pixel += pixelLength) {
                int a = (((int) pixels[pixel] & 0xff));
                int b = ((int) pixels[pixel + 1] & 0xff);
                int g = (((int) pixels[pixel + 2] & 0xff));
                int r = (((int) pixels[pixel + 3] & 0xff));
                Pixel pixelObj = new Pixel(r, g, b);
                this.pixels[row][col] = pixelObj;
                col++;
                if (col == width) {
                    col = 0;
                    row++;
                }
            }
        } else {
            final int pixelLength = 3;
            for (int pixel = 0, row = 0, col = 0; pixel + 2 < pixels.length; pixel += pixelLength) {
                int b = ((int) pixels[pixel] & 0xff);
                int g = (((int) pixels[pixel + 1] & 0xff));
                int r = (((int) pixels[pixel + 2] & 0xff));
                Pixel pixelObj = new Pixel(r, g, b);
                this.pixels[row][col] = pixelObj;
                col++;
                if (col == width) {
                    col = 0;
                    row++;
                }
            }
        }

        this.setCursor(0, 0);
    }

    public int getCursorX() {
        return cursorX;
    }

    public int getCursorY() {
        return cursorY;
    }

    public void setCursor(int x, int y) {
        this.cursorX = x;
        this.cursorY = y;
    }

    public Pixel yieldPixel() throws CloneNotSupportedException {
        int x = this.cursorX;
        int y = this.cursorY;
        this.cursorX++;
        if(this.cursorX >= this.width) {
            this.cursorX = 0;
            this.cursorY++;
        }
        return this.getPixel(x, y);
    }

    public Pixel getPixel(int x, int y) throws RuntimeException, CloneNotSupportedException {
        if(x < 0 || x >= this.width) {
            throw new IllegalArgumentException(String.format("Out-of-bounds x=%d value", x));
        }
        if(y < 0 || y >= this.height) {
            throw new IllegalArgumentException(String.format("Out-of-bounds y=%d value", y));
        }

        return this.pixels[y][x].clone();
    }

    public void setPixel(Pixel pixel, int x, int y) throws RuntimeException {
        if(x < 0 || x >= this.width) {
            throw new IllegalArgumentException(String.format("Out-of-bounds x=%d value", x));
        }
        if(y < 0 || y >= this.height) {
            throw new IllegalArgumentException(String.format("Out-of-bounds y=%d value", y));
        }

        this.pixels[y][x] = pixel;
        this.changedPixels.add(new PixelPosition(pixel, x, y));
    }

    public void commit() {
        for(PixelPosition pixelPosition: this.changedPixels) {
            Color color = new Color(
                pixelPosition.pixel.getR(),
                pixelPosition.pixel.getG(),
                pixelPosition.pixel.getB()
            );
            int rgb = color.getRGB();
            this.image.setRGB(
                pixelPosition.x,
                pixelPosition.y,
                rgb
            );
        }
    }
}

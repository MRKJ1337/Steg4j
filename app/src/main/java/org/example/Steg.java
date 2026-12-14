package org.example;

import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import javax.swing.*;
import java.io.*;
import java.util.*;

public class Steg {
    final public EnhancedImage image;

    Steg(String imagePath) throws IOException {
        this.image = new EnhancedImage(ImageIO.read(new File(imagePath)));
    }

    Steg(BufferedImage image) {
        this.image = new EnhancedImage(image);
    }

    public void hide(String data) throws CloneNotSupportedException {
        if((data.length()) * 8 >= this.image.width * this.image.height * 3) {
            throw new RuntimeException("Cannot store a secret larger than the image.");
        }
        byte[] bytes = data.getBytes();

        this.image.setCursor(0, 0);
        for(byte currentbyte: bytes) {
            int cursorX = 0;
            int cursorY = 0;

            cursorX = this.image.getCursorX();
            cursorY = this.image.getCursorY();
            Pixel pixel = this.image.yieldPixel();
            pixel.setLSB_R((currentbyte >> 7) & 1);
            pixel.setLSB_G((currentbyte >> 6) & 1);
            pixel.setLSB_B((currentbyte >> 5) & 1);
            this.image.setPixel(pixel, cursorX, cursorY);

            cursorX = this.image.getCursorX();
            cursorY = this.image.getCursorY();
            pixel = this.image.yieldPixel();
            pixel.setLSB_R((currentbyte >> 4) & 1);
            pixel.setLSB_G((currentbyte >> 3) & 1);
            pixel.setLSB_B((currentbyte >> 2) & 1);
            this.image.setPixel(pixel, cursorX, cursorY);

            cursorX = this.image.getCursorX();
            cursorY = this.image.getCursorY();
            pixel = this.image.yieldPixel();
            pixel.setLSB_R((currentbyte >> 1) & 1);
            pixel.setLSB_G((currentbyte >> 0) & 1);
            this.image.setPixel(pixel, cursorX, cursorY);
        }

        this.image.commit();
    }

    public String reveal(int length) throws CloneNotSupportedException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        this.image.setCursor(0, 0);
        for(int i = 0; i < length; i++) {
            int recoveredByte = 0;

            Pixel pixel = this.image.yieldPixel();
            recoveredByte |= (pixel.getR() & 1) << 7;
            recoveredByte |= (pixel.getG() & 1) << 6;
            recoveredByte |= (pixel.getB() & 1) << 5;

            pixel = this.image.yieldPixel();
            recoveredByte |= (pixel.getR() & 1) << 4;
            recoveredByte |= (pixel.getG() & 1) << 3;
            recoveredByte |= (pixel.getB() & 1) << 2;

            pixel = this.image.yieldPixel();
            recoveredByte |= (pixel.getR() & 1) << 1;
            recoveredByte |= (pixel.getG() & 1) << 0;

            output.write(recoveredByte);
        }

        byte[] result = output.toByteArray();
        String resultString = new String(result);
        
        return resultString;
    }
}

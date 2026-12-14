package org.example;

public class Pixel implements Cloneable {
    private int r;
    private int g;
    private int b;

    Pixel(int r, int g, int b) throws RuntimeException {
        setR(r);
        setG(g);
        setB(b);
    }

    Pixel(Pixel pixel) throws RuntimeException {
        setR(pixel.getR());
        setG(pixel.getG());
        setB(pixel.getB());
    }

    public int getR() {
        return r;
    }

    public int getG() {
        return g;
    }

    public int getB() {
        return b;
    }

    public void setLSB_R(int bit) {
        int color = (this.r & 0xfe) | bit;
        this.setR(color);
    }

    public void setLSB_G(int bit) {
        int color = (this.g & 0xfe) | bit;
        this.setG(color);
    }

    public void setLSB_B(int bit) {
        int color = (this.b & 0xfe) | bit;
        this.setB(color);
    }
    
    public void setR(int r) {
        if(r < 0 || r > 255) {
            throw new RuntimeException("Invalid r value.");
        }
        this.r = r;
    }

    public void setG(int g) {
        if(g < 0 || g > 255) {
            throw new RuntimeException("Invalid g value.");
        }
        this.g = g;
    }

    public void setB(int b) {
        if(b < 0 || b > 255) {
            throw new RuntimeException("Invalid b value.");
        }
        this.b = b;
    }

    @Override
    public Pixel clone() throws CloneNotSupportedException {
        return (Pixel)super.clone(); 
    }
}

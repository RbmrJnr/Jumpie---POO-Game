package br.ufc.jumpieqx.model;

import java.awt.geom.Rectangle2D;

public abstract class Entidade implements Desenhavel {
    protected double x, y;
    protected int largura, altura;

    public Entidade(double x, double y, int largura, int altura) {
        this.x = x; this.y = y; this.largura = largura; this.altura = altura;
    }

    public Rectangle2D getRect() { return new Rectangle2D.Double(x, y, largura, altura); }
    public double getX() { return x; }
    public double getY() { return y; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public int getLargura() { return largura; }
    public int getAltura() { return altura; }
}

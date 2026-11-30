package br.ufc.jumpieqx.model;

import java.awt.*;

public class Ouro extends Entidade implements Movel {
    private int valor, tick;
    private double baseY;

    public Ouro(double x, double y) { this(x, y, 20); }            // sobrecarga

    public Ouro(double x, double y, int valor) {
        super(x, y, 16, 16);
        this.valor = valor; this.baseY = y;
    }

    @Override public void atualizar() { tick++; y = baseY + Math.sin(tick * 0.08) * 5; }
    public int getValor() { return valor; }

    @Override public void desenhar(Graphics2D g) {
        g.setColor(new Color(255, 205, 40));
        g.fillOval((int) x, (int) y, largura, altura);
    }
}

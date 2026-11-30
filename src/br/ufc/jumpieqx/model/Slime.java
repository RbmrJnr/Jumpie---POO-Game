package br.ufc.jumpieqx.model;

import java.awt.*;

public class Slime extends Enemy {
    public Slime(double x, double y) { super(x, y, HP_PADRAO, 15, 34, 26); vel = 0.6; }

    @Override public void desenhar(Graphics2D g) {
        int px = (int) x, py = (int) y;
        g.setColor(isImune() ? new Color(215, 255, 215) : new Color(60, 190, 80));
        g.fillOval(px, py, largura, altura);
        g.setColor(Color.BLACK);
        g.fillOval(px + 9, py + 8, 5, 5);
        g.fillOval(px + 20, py + 8, 5, 5);
    }
}

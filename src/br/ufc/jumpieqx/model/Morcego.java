package br.ufc.jumpieqx.model;

import java.awt.*;

public class Morcego extends Enemy {
    private double baseY;
    private int tick;

    public Morcego(double x, double y) { super(x, y, HP_PADRAO, 10, 34, 20); vel = 2.2; baseY = y; }

    @Override public void atualizar() {
        super.atualizar();
        tick++;
        y = baseY + Math.sin(tick * 0.1) * 12;
    }

    @Override public void desenhar(Graphics2D g) {
        int px = (int) x, py = (int) y;
        int asa = (tick / 6) % 2 == 0 ? 0 : 6;                       // bate "asas": losango que pulsa
        g.setColor(isImune() ? new Color(255, 205, 205) : new Color(210, 50, 70));
        g.fillPolygon(new int[]{px, px + 17, px + 34, px + 17},
                new int[]{py + 10 - asa, py + 2, py + 10 - asa, py + 20}, 4);
    }
}

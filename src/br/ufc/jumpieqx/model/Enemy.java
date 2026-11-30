package br.ufc.jumpieqx.model;

import java.awt.*;

public class Enemy extends Entidade implements Movel {
    public static final int HP_PADRAO = 6;   // 1, 2 ou 3 golpes (conforme o heroi)

    private int hp;
    private double dano;
    protected double vel = 1, dir = 1;
    private int imune;

    public Enemy(double x, double y) { this(x, y, HP_PADRAO, 15, 30, 28); }  // sobrecarga

    public Enemy(double x, double y, int hp, double dano, int largura, int altura) {
        super(x, y, largura, altura);
        this.hp = hp; this.dano = dano;
    }

    @Override public void atualizar() {
        x += dir * vel;
        if (x < 0 || x + largura > 480) dir = -dir;
        if (imune > 0) imune--;
    }

    public void receberDano(double v) { hp -= (int) v; }
    public boolean estaMorto() { return hp <= 0; }
    public double getDano() { return dano; }
    public boolean isImune() { return imune > 0; }
    public void ativarImunidade() { imune = 25; }

    @Override public void desenhar(Graphics2D g) {
        g.setColor(Color.RED);
        g.fillRect((int) x, (int) y, largura, altura);
    }
}

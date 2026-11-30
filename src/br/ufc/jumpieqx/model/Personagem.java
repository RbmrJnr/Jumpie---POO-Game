package br.ufc.jumpieqx.model;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;

public class Personagem extends Entidade implements Movel {
    public static final double GRAVIDADE = 0.35;

    private String nome;
    private int hp, hpMax, golpesParaMatar;
    private double dano, forcaPulo, vx, vy;
    private int atk, atkCd, inv, facing = 1;

    public Personagem(String nome) { this(nome, 100, 2, 12.5); }   // sobrecarga

    public Personagem(String nome, int hp, int golpesParaMatar, double forcaPulo) {
        super(0, 0, 30, 30);
        this.nome = nome; this.hp = hp; this.hpMax = hp;
        this.golpesParaMatar = golpesParaMatar;
        this.dano = (double) Enemy.HP_PADRAO / golpesParaMatar;
        this.forcaPulo = forcaPulo;
    }

    @Override public void atualizar() {
        vy += GRAVIDADE; y += vy; x += vx;
        if (atk > 0) atk--;
        if (atkCd > 0) atkCd--;
        if (inv > 0) inv--;
    }

    public boolean atacar() {
        if (atkCd > 0) return false;
        atk = 20; atkCd = 12;
        return true;
    }

    /** Golpe para baixo (pogo). So existe enquanto o ataque esta ativo. */
    public Rectangle2D getGolpe() {
        return atk > 0 ? new Rectangle2D.Double(x - 12, y + altura - 8, largura + 24, 44) : null;
    }

    public void quicar() { vy = -forcaPulo; }
    public double getVy() { return vy; }

    public void receberDano(double valor) {
        if (inv > 0) return;
        hp = Math.max(0, hp - (int) valor);
        inv = 90;
    }
    public void receberDano() { receberDano(10); }                  // sobrecarga

    public boolean estaVivo() { return hp > 0; }
    public void setVx(double vx) { this.vx = vx; if (vx != 0) facing = vx > 0 ? 1 : -1; }
    public String getNome() { return nome; }
    public int getHp() { return hp; }
    public int getHpMax() { return hpMax; }
    public double getDano() { return dano; }
    public int getGolpesParaMatar() { return golpesParaMatar; }

    protected Color getCor() { return Color.GRAY; }                 // sobrescrita nos herois

    @Override public void desenhar(Graphics2D g) {
        Composite antigo = g.getComposite();
        if (inv > 0 && (inv / 4) % 2 == 0)                          // pisca sem sumir
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
        int px = (int) x, py = (int) y;
        g.setColor(getCor());
        g.fillOval(px, py, largura, altura);                        // bolinha
        g.setColor(Color.WHITE);
        g.fillOval(px + (facing > 0 ? 17 : 7), py + 8, 6, 6);       // olho
        desenharEspada(g, px + largura / 2, py + altura / 2);
        g.setComposite(antigo);
    }

    /** Espada levantada em repouso; ao atacar gira ate apontar para baixo, com rastro. */
    private void desenharEspada(Graphics2D g, int cx, int cy) {
        double repouso = -2.6 * facing;
        double p = atk > 0 ? 1.0 - atk / 20.0 : -1;                 // progresso do golpe 0..1
        AffineTransform original = g.getTransform();
        if (p >= 0) {
            for (int k = 3; k >= 1; k--) {                          // rastro
                g.setTransform(original);
                g.rotate(repouso * (1 - suave(Math.max(0, p - 0.07 * k))), cx, cy);
                g.setColor(new Color(255, 255, 255, 70 - k * 15));
                g.fillRoundRect(cx - 2, cy + 10, 4, 34, 3, 3);
            }
        }
        g.setTransform(original);
        g.rotate(p >= 0 ? repouso * (1 - suave(p)) : repouso, cx, cy);
        g.setColor(new Color(235, 238, 250));
        g.fillRoundRect(cx - 2, cy + 10, 4, 34, 3, 3);              // lamina
        g.setColor(new Color(120, 80, 40));
        g.fillRect(cx - 5, cy + 8, 10, 3);                          // guarda
        g.setTransform(original);
    }

    private static double suave(double t) { return 1 - Math.pow(1 - t, 3); }   // ease-out
}

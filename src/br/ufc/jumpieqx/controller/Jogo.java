package br.ufc.jumpieqx.controller;

import br.ufc.jumpieqx.model.*;
import java.awt.geom.Rectangle2D;
import java.util.*;
import java.util.List;
import java.util.concurrent.locks.LockSupport;

public class Jogo implements Runnable {
    public static final int LARGURA = 480, ALTURA = 720;
    public enum Estado { MENU, JOGANDO, FIM }

    private Estado estado = Estado.MENU;
    private Personagem heroi;
    private final List<Enemy> inimigos = new ArrayList<>();
    private final List<Ouro> ouros = new ArrayList<>();
    private final Random rnd = new Random();
    private double camY, topoY, startY, metros;
    private int bonus, recorde;
    private volatile boolean esq, dir, rodando = true;
    private int pedidoAtaque;      // buffer: o apertar espera ate 10 quadros
    private boolean chaoAtivo;   // chao inicial: some no primeiro golpe certo
    private double chaoY;
    private Runnable aoAtualizar;

    public void setAoAtualizar(Runnable r) { aoAtualizar = r; }

    public void iniciarThread() { new Thread(this, "game-loop").start(); }

    @Override public void run() {
        final long passo = 1_000_000_000L / 60;            // logica sempre a 60 passos/s
        long proximo = System.nanoTime();
        while (rodando) {
            long agora = System.nanoTime();
            int n = 0;
            while (proximo <= agora && n < 5) { atualizar(); proximo += passo; n++; }
            if (n == 5) proximo = agora;                    // atrasou demais: nao acumula
            if (aoAtualizar != null) aoAtualizar.run();     // desenha 1 quadro
            long espera = proximo - System.nanoTime();
            if (espera > 0) LockSupport.parkNanos(espera);
        }
    }

    public synchronized void iniciar(int tipo) {
        heroi = tipo == 2 ? new Ladino() : tipo == 3 ? new Mago() : new Guerreiro();
        inimigos.clear(); ouros.clear();
        bonus = 0; metros = 0; camY = 0;
        chaoY = ALTURA - 100; chaoAtivo = true;
        heroi.setX(LARGURA / 2.0 - 14); heroi.setY(chaoY - heroi.getAltura());
        startY = heroi.getY();
        heroi.quicar();
        Enemy primeiro = new Slime(heroi.getX() - 3, chaoY - 170);
        inimigos.add(primeiro);
        topoY = primeiro.getY();
        gerar();
        estado = Estado.JOGANDO;
    }

    public synchronized void voltarMenu() { estado = Estado.MENU; }

    private void gerar() {
        while (topoY > camY - 150) {
            topoY -= 70 + rnd.nextInt(45);
            double x = rnd.nextInt(LARGURA - 40);
            double chanceMorcego = Math.min(0.6, 0.25 + metros / 3000);
            inimigos.add(rnd.nextDouble() < chanceMorcego ? new Morcego(x, topoY) : new Slime(x, topoY));
            if (rnd.nextInt(3) == 0) ouros.add(new Ouro(rnd.nextInt(LARGURA - 20), topoY + 45));
        }
        inimigos.removeIf(e -> e.getY() > camY + ALTURA + 60);
        ouros.removeIf(o -> o.getY() > camY + ALTURA + 60);
    }

    public synchronized void atualizar() {
        if (estado != Estado.JOGANDO) return;
        if (pedidoAtaque > 0) { pedidoAtaque--; if (heroi.atacar()) pedidoAtaque = 0; }
        heroi.setVx(((dir ? 1 : 0) - (esq ? 1 : 0)) * 5);
        heroi.atualizar();
        if (heroi.getX() + heroi.getLargura() < 0) heroi.setX(LARGURA);
        if (heroi.getX() > LARGURA) heroi.setX(-heroi.getLargura());
        if (chaoAtivo && heroi.getVy() > 0 && heroi.getY() + heroi.getAltura() >= chaoY) {
            heroi.setY(chaoY - heroi.getAltura());
            heroi.quicar();     // chao inicial quica sozinho
        }
        for (Enemy e : inimigos) e.atualizar();
        for (Ouro o : ouros) o.atualizar();

        Rectangle2D golpe = heroi.getGolpe(), corpo = heroi.getRect();
        for (Enemy e : new ArrayList<>(inimigos)) {
            if (e.isImune()) continue;
            if (golpe != null && golpe.intersects(e.getRect())) {      // acertou: pulo!
                e.receberDano(heroi.getDano());
                e.ativarImunidade();
                heroi.quicar();
                chaoAtivo = false;
                bonus += 10;
                if (e.estaMorto()) { inimigos.remove(e); bonus += 50; }
            } else if (heroi.getVy() > 0 && corpo.intersects(e.getRect())) { // caiu/encostou: dano (subindo atravessa)
                heroi.receberDano(e.getDano());
                e.ativarImunidade();
            }
        }
        for (Ouro o : new ArrayList<>(ouros))
            if (corpo.intersects(o.getRect())) { bonus += o.getValor(); ouros.remove(o); }

        if (heroi.getY() < camY + ALTURA * 0.4) camY = heroi.getY() - ALTURA * 0.4;
        metros = Math.max(metros, (startY - heroi.getY()) / 10);
        gerar();
        if (!heroi.estaVivo() || heroi.getY() > camY + ALTURA) {
            estado = Estado.FIM;
            recorde = Math.max(recorde, getPontos());
        }
    }

    public synchronized void atacar() { if (estado == Estado.JOGANDO) pedidoAtaque = 10; }
    public void setEsq(boolean b) { esq = b; }
    public void setDir(boolean b) { dir = b; }
    public boolean isChaoAtivo() { return chaoAtivo; }
    public double getChaoY() { return chaoY; }
    public int getPontos() { return bonus + (int) metros; }
    public int getRecorde() { return recorde; }
    public Estado getEstado() { return estado; }
    public Personagem getHeroi() { return heroi; }
    public double getCamY() { return camY; }
    public List<Enemy> getInimigos() { return inimigos; }
    public List<Ouro> getOuros() { return ouros; }
}

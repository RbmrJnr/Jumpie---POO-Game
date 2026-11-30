package br.ufc.jumpieqx.controller;

import java.awt.event.*;
import java.util.*;
import javax.swing.Timer;

public class GameKeyHandler extends KeyAdapter {
    private final Jogo jogo;
    private final Set<Integer> pressionadas = new HashSet<>();
    private final Map<Integer, Timer> soltando = new HashMap<>();

    public GameKeyHandler(Jogo jogo) { this.jogo = jogo; }

    @Override public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        Timer pendente = soltando.remove(k);          // o Linux manda "soltou+apertou" ao segurar
        if (pendente != null) pendente.stop();        // a tecla na verdade continua apertada
        if (!pressionadas.add(k)) return;             // repeticao automatica: ignora

        switch (k) {
            case KeyEvent.VK_LEFT: case KeyEvent.VK_A: jogo.setEsq(true); break;
            case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: jogo.setDir(true); break;
            case KeyEvent.VK_SPACE: case KeyEvent.VK_J: jogo.atacar(); break;
            case KeyEvent.VK_1: if (jogo.getEstado() == Jogo.Estado.MENU) jogo.iniciar(1); break;
            case KeyEvent.VK_2: if (jogo.getEstado() == Jogo.Estado.MENU) jogo.iniciar(2); break;
            case KeyEvent.VK_3: if (jogo.getEstado() == Jogo.Estado.MENU) jogo.iniciar(3); break;
            case KeyEvent.VK_R: case KeyEvent.VK_ENTER:
                if (jogo.getEstado() == Jogo.Estado.FIM) jogo.voltarMenu(); break;
        }
    }

    @Override public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        Timer t = new Timer(15, ev -> {               // so solta de verdade se nao reapertar em 15 ms
            soltando.remove(k);
            pressionadas.remove(k);
            if (k == KeyEvent.VK_LEFT || k == KeyEvent.VK_A) jogo.setEsq(false);
            if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) jogo.setDir(false);
        });
        t.setRepeats(false);
        soltando.put(k, t);
        t.start();
    }
}

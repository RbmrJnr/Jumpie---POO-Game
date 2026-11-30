package br.ufc.jumpieqx.view;

import br.ufc.jumpieqx.controller.*;
import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.Timer;

public class MainFramePanel extends JFrame {
    private final DrawPanel drawPanel;
    private final HUDPanel hud;

    public MainFramePanel(Jogo jogo) {
        super("Jumpie");
        drawPanel = new DrawPanel(jogo);
        hud = new HUDPanel(jogo);
        setLayout(new BorderLayout());
        add(hud, BorderLayout.NORTH);
        add(drawPanel, BorderLayout.CENTER);
        addKeyListener(new GameKeyHandler(jogo));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        new Timer(100, e -> hud.repaint()).start();      // HUD muda pouco: 10x por segundo basta
    }

    /** Chamado pela thread do jogo a cada quadro. */
    public void atualizarTela() { drawPanel.renderizar(); }
}

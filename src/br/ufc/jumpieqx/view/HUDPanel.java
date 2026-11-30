package br.ufc.jumpieqx.view;

import br.ufc.jumpieqx.controller.Jogo;
import br.ufc.jumpieqx.model.Personagem;
import java.awt.*;
import javax.swing.JPanel;

public class HUDPanel extends JPanel {
    private final Jogo jogo;

    public HUDPanel(Jogo jogo) {
        this.jogo = jogo;
        setPreferredSize(new Dimension(Jogo.LARGURA, 40));
        setBackground(new Color(20, 15, 45));
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        synchronized (jogo) {
            Personagem h = jogo.getHeroi();
            if (h != null) {
                g.drawString(h.getNome(), 10, 26);
                g.setColor(Color.DARK_GRAY);
                g.fillRect(110, 12, 120, 14);
                g.setColor(new Color(220, 60, 60));
                g.fillRect(110, 12, 120 * h.getHp() / h.getHpMax(), 14);
                g.setColor(Color.WHITE);
                g.drawString("Pontos: " + jogo.getPontos(), 260, 26);
            } else {
                g.drawString("Recorde: " + jogo.getRecorde(), 10, 26);
            }
        }
    }
}

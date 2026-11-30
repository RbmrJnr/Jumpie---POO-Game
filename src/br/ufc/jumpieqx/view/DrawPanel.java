package br.ufc.jumpieqx.view;

import br.ufc.jumpieqx.controller.Jogo;
import br.ufc.jumpieqx.model.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

public class DrawPanel extends JPanel {
    private final Jogo jogo;
    private Image tela;                                   // quadro desenhado fora da tela
    private final Font titulo = new Font("SansSerif", Font.BOLD, 56);
    private final Font texto = new Font("SansSerif", Font.PLAIN, 20);
    private final Font pequena = new Font("SansSerif", Font.PLAIN, 15);

    public DrawPanel(Jogo jogo) {
        this.jogo = jogo;
        setPreferredSize(new Dimension(Jogo.LARGURA, Jogo.ALTURA));
        setOpaque(true);
    }

    /** Chamado pela THREAD DO JOGO: desenha fora da tela e joga o quadro direto na janela. */
    public void renderizar() {
        if (!isShowing()) return;
        if (tela == null) {
            GraphicsConfiguration gc = getGraphicsConfiguration();
            if (gc == null) return;
            tela = gc.createCompatibleImage(Jogo.LARGURA, Jogo.ALTURA);
        }
        Graphics2D g = (Graphics2D) tela.getGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        synchronized (jogo) { desenharCena(g); }
        g.dispose();

        Graphics gp = getGraphics();
        if (gp != null) { gp.drawImage(tela, 0, 0, null); gp.dispose(); }
        Toolkit.getDefaultToolkit().sync();
    }

    @Override protected void paintComponent(Graphics g) {  // so quando o sistema pede (expose)
        super.paintComponent(g);
        if (tela != null) g.drawImage(tela, 0, 0, null);
    }

    private void desenharCena(Graphics2D g) {
        g.setColor(new Color(32, 26, 72));
        g.fillRect(0, 0, Jogo.LARGURA, Jogo.ALTURA);

        if (jogo.getEstado() == Jogo.Estado.MENU) { menu(g); return; }

        g.translate(0, -jogo.getCamY());
        if (jogo.isChaoAtivo()) {
            g.setColor(new Color(70, 190, 90));
            g.fillRect(0, (int) jogo.getChaoY(), Jogo.LARGURA, 100);
        }
        List<Entidade> todos = new ArrayList<>();          // polimorfismo: tudo e Entidade
        todos.addAll(jogo.getInimigos());
        todos.addAll(jogo.getOuros());
        todos.add(jogo.getHeroi());
        for (Entidade e : todos) e.desenhar(g);
        g.translate(0, jogo.getCamY());

        if (jogo.getEstado() == Jogo.Estado.FIM) {
            g.setColor(new Color(0, 0, 0, 170));
            g.fillRect(0, 0, Jogo.LARGURA, Jogo.ALTURA);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 44));
            centro(g, "GAME OVER", 330);
            g.setFont(texto);
            centro(g, "Pontos: " + jogo.getPontos() + "  Recorde: " + jogo.getRecorde(), 375);
            centro(g, "Pressione R para o menu", 415);
        }
    }

    private void menu(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(titulo);  centro(g, "JUMPIE", 200);
        g.setFont(texto);
        centro(g, "Escolha seu personagem:", 270);
        centro(g, "[1] Guerreiro (azul) - NORMAL: 2 golpes", 320);
        centro(g, "[2] Ladino (laranja) - FACIL: 3 golpes, pula alto", 355);
        centro(g, "[3] Mago (roxo) - DIFICIL: 1 golpe, pula menos", 390);
        g.setFont(pequena);
        centro(g, "Setas/AD movem  |  ESPACO ataca para baixo", 470);
        centro(g, "Acerte o inimigo por cima para pular!", 495);
    }

    private void centro(Graphics2D g, String s, int y) {
        g.drawString(s, (Jogo.LARGURA - g.getFontMetrics().stringWidth(s)) / 2, y);
    }
}

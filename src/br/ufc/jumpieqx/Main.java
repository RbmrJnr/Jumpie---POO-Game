package br.ufc.jumpieqx;

import br.ufc.jumpieqx.controller.Jogo;
import br.ufc.jumpieqx.view.MainFramePanel;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Pipeline XRender costuma engasgar no Linux; precisa ser definido antes de qualquer AWT.
        if (System.getProperty("sun.java2d.xrender") == null)
            System.setProperty("sun.java2d.xrender", "false");

        Jogo jogo = new Jogo();
        SwingUtilities.invokeLater(() -> {
            MainFramePanel frame = new MainFramePanel(jogo);
            jogo.setAoAtualizar(frame::atualizarTela);
            frame.setVisible(true);
            jogo.iniciarThread();
        });
    }
}
 
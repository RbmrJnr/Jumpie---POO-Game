package br.ufc.jumpieqx.model;

import java.awt.Color;

public class Guerreiro extends Personagem {
    public Guerreiro() { super("Guerreiro", 100, 2, 12.5); }
    @Override protected Color getCor() { return new Color(60, 110, 220); }
}

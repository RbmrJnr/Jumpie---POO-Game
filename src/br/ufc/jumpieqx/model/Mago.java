package br.ufc.jumpieqx.model;

import java.awt.Color;

public class Mago extends Personagem {
    public Mago() { super("Mago", 80, 1, 11.8); }
    @Override protected Color getCor() { return new Color(150, 80, 200); }
}

package br.ufc.jumpieqx.model;

import java.awt.Color;

public class Ladino extends Personagem {
    public Ladino() { super("Ladino", 120, 3, 14.5); }
    @Override protected Color getCor() { return new Color(240, 150, 40); }
}

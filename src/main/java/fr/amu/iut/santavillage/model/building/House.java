package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.common.Clean;

import java.util.ArrayList;

public class House extends Building {
    public House(Integer id, String name, Integer surface, Integer capacity, boolean outdoor, Clean clean, ArrayList<Character> cHere, Integer totalC) {
        super(id, name, surface, capacity, outdoor, clean, cHere, totalC);
    }

    @Override
    public boolean canAccept(Character c) {
        return false;
    }
    @Override
    protected void startActivity(Character c) {}
}

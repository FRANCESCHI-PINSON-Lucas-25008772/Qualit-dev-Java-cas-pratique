package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.common.Clean;

import java.util.ArrayList;

public class House extends Building {
    public House(Integer id, String name, Integer surface, Integer capacity, Clean clean, Integer totalC, ArrayList<Character> cHere){
        super(id, name, surface, capacity, clean, totalC, cHere);
    }

}

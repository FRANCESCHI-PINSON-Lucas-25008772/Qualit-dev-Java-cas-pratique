package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.common.Clean;
import java.util.ArrayList;

public class SantaHouse extends House {
    private static final int DEFAULT_SURFACE = 100;
    private static boolean alreadyCreated = false; // To check if there is only one

    public SantaHouse(Integer id, String name, Integer surface,
                      Integer capacity, boolean outdoor, Clean clean,
                      ArrayList<Character> cHere, Integer totalC) {
        super(id, name, surface, capacity, outdoor, clean, cHere, totalC);
        santaHouseCreated();
    }
    public SantaHouse(Integer id, String name, Clean clean) {
        super(id, name, DEFAULT_SURFACE, 0, false, clean, null, 0);
        santaHouseCreated();
    }

    //To pass alreadyCreated from false to true
    private static synchronized void santaHouseCreated() {
        if (alreadyCreated) throw new IllegalStateException("Santa doesn't need vacation house, one is enough");
        alreadyCreated = true;
    }
}

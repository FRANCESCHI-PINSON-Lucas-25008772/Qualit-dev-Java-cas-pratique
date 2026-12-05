package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.common.Clean;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class ClockTower extends House{
    private static final int DEFAULT_SURFACE = 20;
    private static boolean alreadyCreated = false; // To check if there is only one
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private int christmasMagic;

    public ClockTower(Integer id, String name, Integer surface,
                      Integer capacity, boolean outdoor, Clean clean,
                      ArrayList<Character> cHere, Integer totalC) {
        super(id, name, surface, capacity, outdoor, clean, cHere, totalC);
        clockTowerCreated();
        this.christmasMagic = 0;
    }
    public ClockTower(Integer id, String name, Clean clean) {
        super(id, name, DEFAULT_SURFACE, 0, false, clean, null, 0);
        clockTowerCreated();
    }

    //To pass alreadyCreated from false to true
    private static synchronized void clockTowerCreated() {
        if (alreadyCreated) throw new IllegalStateException("Not a watch, just lift your head to see the time");
        alreadyCreated = true;
    }

    //Christmas magic
    //get
    public int getChristmasMagic() {return christmasMagic;}
    //add or remove some Christmas magic
    public int changeChristmasMagic(int change){
        this.christmasMagic = this.christmasMagic + change; //should christmasMagic be able to go in negative?
        return this.christmasMagic;
    }

    //Time
    //get
    public LocalTime getTime(){return LocalTime.now();}
    //in good format
    public String getTimeInFormat(){return getTime().format(TIME_FORMATTER);}
}

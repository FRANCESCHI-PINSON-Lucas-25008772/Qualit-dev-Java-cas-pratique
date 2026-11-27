package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.common.Degre;
import java.util.Objects;

import java.util.Objects;
import java.util.ArrayList;

public abstract class Building{
    private Integer id;
    private String name;
    private final Integer surface;
    private final Integer capacity;
    private final Clean clean;
    private Integer totalC; // how many characters presents in the building
    private List<Character> cPresents; // which characters in the building

    public Building(){
        id = 0;
        name = "";
        surface = 1;
        capacity = 1;
        clean = 'CORRECT';
        totalC = 0;
        cPresents = new ArrayList<>();
    }
    
    //getters
    public Integer getId(){return id;}
    public String getName(){return name;}
    public Integer getSurface(){return surface;}
    public Integer getCapacity(){return capacity;}
    public Clean getClean(){return clean;}
    public Integer getTotalC(){return totalC;}
    public List<Character> getCPresents(){return cPresents;}

    //setters
    public Integer setId(){this.id = id;}
    public String setName(){this.name = name;}
    public Integer setSurface(){this.surface = surface;}
    public Integer setCapacity(){this.capacity = capacity;}
    public Clean setClean(){this.clean = clean;}
    public Integer setTotalC(){this.totalC = totalC;}
    public List<Character> setCPresents(){this.cPresents = cPresents;}

    //Show the building's specs.
    public void showBuilding(){
        if (id == null){
            System.out.println("Building doesn't exist");
            return;
        }
    }
    //Show the list of characters in the building.
    public void showCharacters(){
        if (cPresents == null || cPresents.isEmpty()){
            System.out.println("Building empty");
            return;	
        }
        System.out.println("Characters currently in the building " + name + " :");
        for (Characters character in Building){
            System.out.println(" - " + Character);
        }

    }

}
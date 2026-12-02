package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.common.Clean;

import java.util.ArrayList;

public abstract class Building{
    private Integer id;
    private String name;
    private final Integer surface;
    private final Integer capacity;
    private Clean clean;
    private Integer totalC; // how many characters presents in the building
    private ArrayList<Character> cPresents; // which characters in the building

    public Building(Integer id, String name, Integer surface, Integer capacity, Clean clean, Integer totalC, ArrayList<Character> cPresents){
        this.id = id;
        this.name = name;
        this.surface = surface;
        this.capacity = capacity;
        this.clean = clean;
        this.totalC = totalC;
        this.cPresents = cPresents;
    }
    
    //getters
    public Integer getId(){return id;}
    public String getName(){return name;}
    public Integer getSurface(){return surface;}
    public Integer getCapacity(){return capacity;}
    public Clean getClean(){return clean;}
    public Integer getTotalC(){return totalC;}
    public ArrayList<Character> getCPresents(){return cPresents;}

    //setters
    public void setId(Integer id){this.id = id;}
    public void setName(String name){this.name = name;}
    public void setClean(Clean clean){this.clean = clean;}
    public void setTotalC(Integer totalC){this.totalC = totalC;}
    public void setCPresents(ArrayList<Character> cPresents){this.cPresents = cPresents;}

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
        for (Character character : cPresents){
            System.out.println(" - " + character);
        }

    }

}
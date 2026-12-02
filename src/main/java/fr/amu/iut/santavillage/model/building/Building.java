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
    private ArrayList<Character> cHere; // which characters in the building

    public Building(Integer id, String name, Integer surface, Integer capacity, Clean clean, Integer totalC, ArrayList<Character> cHere){
        this.id = id;
        this.name = name;
        this.surface = surface;
        this.capacity = capacity;
        this.clean = clean;
        this.totalC = totalC;
        this.cHere = cHere;
    }
    
    //getters
    public Integer getId(){return id;}
    public String getName(){return name;}
    public Integer getSurface(){return surface;}
    public Integer getCapacity(){return capacity;}
    public Clean getClean(){return clean;}
    public Integer getTotalC(){return totalC;}
    public ArrayList<Character> getCHere(){return cHere;}

    //setters
    public void setId(Integer id){this.id = id;}
    public void setName(String name){this.name = name;}
    public void setClean(Clean clean){this.clean = clean;}
    public void setTotalC(Integer totalC){this.totalC = totalC;}
    public void setCHere(ArrayList<Character> cHere){this.cHere = cHere;}

    //Show the building's specs.
    public String showBuilding(){
        if (id == null) return "Building doesn't exist";
        return "Building \nid : " + id +
                "\n name : " + name +
                "\n surface : " + surface +
                "\n capacity : " + capacity +
                "\n total characters  inside : " + totalC +
                "\n which characters are here : " + cHere; // cHere.showCharacters() plutôt mais je dois refaire mon affichage.

    }
    //Show the list of characters in the building.
    public String showCharacters(){
        if (cHere == null || cHere.isEmpty()){
            return "Building is empty";
        }
        return "Bob";
//        System.out.println("Characters currently in the building " + name + " :");
//        for (Character character : cHere){
//            System.out.println(" - " + character);
//        }

    }

}
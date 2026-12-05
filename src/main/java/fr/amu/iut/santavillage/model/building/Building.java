package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.common.Clean;

import java.util.ArrayList;

public abstract class Building{
    private Integer id;
    private String name;
    private final Integer surface;
    private final Integer capacity;
    private final boolean outdoor;
    private Clean clean;
    private ArrayList<Character> cHere; // which characters in the building
    private Integer totalC; // how many characters presents in the building

    public Building(Integer id, String name, Integer surface, Integer capacity, boolean outdoor, Clean clean, ArrayList<Character> cHere, Integer totalC){
        if (capacity <0) throw new IllegalArgumentException("Capacity cannot be negative.");
        if (surface <=0)throw new IllegalArgumentException("Surface must be positive.");
        this.id = id;
        this.name = name;
        this.surface = surface;
        this.capacity = capacity;
        this.outdoor = outdoor;
        this.clean = clean!= null ? clean : Clean.BON;
        this.cHere = cHere != null ? new ArrayList<Character>(cHere) : new ArrayList<Character>();
        this.totalC = this.cHere.size();
    }

    //getters
    public Integer getId(){return id;}
    public String getName(){return name;}
    public Integer getSurface(){return surface;}
    public Integer getCapacity(){return capacity;}
    public boolean getOutdoor(){return outdoor;}
    public Clean getClean(){return clean;}
    public Integer getTotalC(){return totalC;}
    public ArrayList<Character> getCHere(){return cHere;}

    //setters
    public void setId(Integer id){this.id = id;}
    public void setName(String name){this.name = name;}
    public void setClean(Clean clean){this.clean = clean;}
    public void setCHere(ArrayList<Character> cHere){
        this.cHere = cHere != null ? new ArrayList<Character>(cHere) : new ArrayList<Character>();
        this.totalC = this.cHere.size();
    }

    //State of the building
    //Empty Building
    public boolean isEmpty() {
        return cHere.isEmpty();
    }
    //Full Building
    public boolean isFull() {
        return cHere.size() >= capacity;
    }
    //Can a character enter?
    protected boolean availability(Character c) {
        return c != null && capacity > 0 && !isFull() && !cHere.contains(c);
    }
    //Use to check if the type of character can enter
    public abstract boolean canAccept(Character c);

    //Moving in and out of building
    //A character enter
    public void addCharacter(Character character) {
        if (!canAccept(character)) {
            throw new IllegalStateException("Cannot add character to building " + name);
        }
        cHere.add(character);
        totalC = cHere.size();
    }
    //A character leave
    public void removeCharacter(Character character) {
        if (character == null || !cHere.remove(character)) {
            throw new IllegalArgumentException("Character is not in building " + name);
        }
        totalC = cHere.size();
    }

    //Maintenance
    public String canBeMaintained(){
        if (!isEmpty() || clean == Clean.BON) return getName() + " is already clean!";
        setClean(Clean.BON);
        return getName() + " is now clean!";
    }

    //Activities
    public void doingActivity(){
        for (Character c : new ArrayList<Character>(cHere)){
            startActivity(c);
        }
    }
    protected abstract void startActivity(Character c);

    //Show the building's specs.
    public String showBuilding(){
        if (id == null) return "Building doesn't exist";
        return "Building \nid : " + id +
                "\n name : " + name +
                "\n surface : " + surface +
                "\n capacity : " + capacity +
                "\n cleanliness : " + clean +
                "\n total characters  inside : " + totalC +
                "\n which characters are here : " + this.showCharacters();

    }
    //Show the list of cs in the building.
    public String showCharacters(){
        if (cHere == null || cHere.isEmpty()){
            return "Building is empty";
        }
        StringBuilder sb = new StringBuilder();
        for (Character c : cHere) {
            sb.append("\n - ").append(c).append("\n");
        }
        return sb.toString();

    }

    //
    public void gettingDirty(){
        if (clean == null) return;
        else if(clean == Clean.BON) setClean(Clean.CORRECT);
        else setClean(Clean.MAUVAIS);
    }
}

package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.common.Clean;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HouseTest {
    //Testing GET
    //Test getId
    @org.junit.jupiter.api.Test
    void TestGetId(){
        House santaClausHouse = new House(5, "Santa Claus House", 1, 0, false, Clean.MAUVAIS, null, 0);
        assertEquals(5, santaClausHouse.getId());
    }
    //Test getName
    @org.junit.jupiter.api.Test
    void TestGetName(){
        House santaClausHouse = new House(1, "Santa Claus House", 1, 0, false, Clean.MAUVAIS, null, 0);
        assertEquals("Santa Claus House", santaClausHouse.getName());
    }
    //Test getSurface
    @org.junit.jupiter.api.Test
    void TestGetSurface(){
        House santaClausHouse = new House(1, "Santa Claus House", 51, 0, false, Clean.MAUVAIS, null, 0);
        assertEquals(51, santaClausHouse.getSurface());
    }
    //Test getCapacity
    @org.junit.jupiter.api.Test
    void TestGetCapacity(){
        House santaClausHouse = new House(1, "Santa Claus House", 1, 0, false, Clean.MAUVAIS, null, 0);
        assertEquals(0, santaClausHouse.getCapacity());
    }
    //Test getClean
    @org.junit.jupiter.api.Test
    void TestGetClean(){
        House santaClausHouse = new House(1, "Santa Claus House", 1, 0, false, Clean.MAUVAIS, null, 0);
        assertEquals(Clean.MAUVAIS, santaClausHouse.getClean());
    }
//    // test getCHere
//    @org.junit.jupiter.api.Test
//    void TestGetCHere(){
//        House santaClausHouse = new House(1, "Santa Claus House", 1, 0, false, Clean.MAUVAIS, null, 0);
//        assertEquals(, santaClausHouse.getCHere());
//    }

    //Testing SET
    //Test setId
    @org.junit.jupiter.api.Test
    void TestSetId(){
        House santaClausHouse = new House(1, "Santa Claus House", 1, 0, false, Clean.MAUVAIS, null, 0);
        santaClausHouse.setId(5);
        assertEquals(5, santaClausHouse.getId());
    }
    //Test setName
    @org.junit.jupiter.api.Test
    void TestSetName(){
        House santaClausHouse = new House(1, "Santa Claus House", 1, 0, false, Clean.MAUVAIS, null, 0);
        santaClausHouse.setName("Factory of sadness");
        assertEquals("Factory of sadness", santaClausHouse.getName());
    }
    //Test setClean
    @org.junit.jupiter.api.Test
    void TestSetClean(){
        House santaClausHouse = new House(1, "Santa Claus House", 1, 0, false, Clean.MAUVAIS, null, 0);
        santaClausHouse.setClean(Clean.CORRECT);
        assertEquals(Clean.CORRECT, santaClausHouse.getClean());
    }
    //Test setCHere -- NO CHARACTERS YET
    //@org.junit.jupiter.api.Test
//    void TestSetCHere(){
//        House santaClausHouse = new House(1, "Santa Claus House", 1, 0, false, Clean.MAUVAIS, null, 0);
//        santaClausHouse.setCHere();
//        assertEquals(, santaClausHouse.getCHere());
//    }


    //Testing SHOW
    //Test showBuilding
    @org.junit.jupiter.api.Test
    void showBuilding() {
        House santaClausHouse = new House(1, "Santa Claus House", 1, 0, false, Clean.MAUVAIS, null, 0);

        assertEquals("Building \nid : 1" +
                        "\n name : Santa Claus House" +
                        "\n surface : 1" +
                        "\n capacity : 0" +
                        "\n cleanliness : MAUVAIS" +
                        "\n total characters  inside : 0" +
                        "\n which characters are here : Building is empty",
                santaClausHouse.showBuilding());
    }
    //Test showCharacters
    @org.junit.jupiter.api.Test
    void showBuildingWhenBuildingNotExist(){
        House emptyhouse = new House(null, "Bob House", 1, 0, false, Clean.MAUVAIS, null, 0);
        assertEquals("Building doesn't exist", emptyhouse.showBuilding());
    }
}
package fr.amu.iut.santavillage.model.building;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.ChristmasFairy;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.character.LivingSnowman;
import fr.amu.iut.santavillage.model.character.NorthSpirit;
import fr.amu.iut.santavillage.model.character.PostalElf;
import fr.amu.iut.santavillage.model.character.Reindeer;
import fr.amu.iut.santavillage.model.character.VisitingChild;
import fr.amu.iut.santavillage.model.common.Cleanliness;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.food.Food;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the automatic activity of each kind of building.
 */
class ActivitiesTest {

    private static final int ONE_ACTIVITY = Character.INITIAL_MAGIC + Character.ACTIVITY_MAGIC_GAIN;

    @Test
    @DisplayName("Dans un atelier, lutins et fées travaillent")
    void workshop_makesWorkersWork() throws VillageException {
        Workshop workshop = new Workshop("Workshop", 80, 5);
        Elf elf = new Elf("Pipo", Gender.MALE, 120);
        ChristmasFairy fairy = new ChristmasFairy("Clochette", Gender.FEMALE, 300);
        workshop.addCharacter(elf);
        workshop.addCharacter(fairy);
        workshop.runActivities();
        assertTrue(elf.isWorking());
        assertEquals(ONE_ACTIVITY, fairy.getMagic());
    }

    @Test
    @DisplayName("Dans un bureau de poste, les elfes postiers travaillent")
    void postOffice_makesPostalElvesWork() throws VillageException {
        PostOffice postOffice = new PostOffice("Post office", 60, 5);
        PostalElf postalElf = new PostalElf("Lettie", Gender.FEMALE, 90);
        postOffice.addCharacter(postalElf);
        postOffice.runActivities();
        assertTrue(postalElf.isWorking());
    }

    @Test
    @DisplayName("Dans une école de magie, les êtres fantastiques se comportent comme tels")
    void magicSchool_makesFantasticBehave() throws VillageException {
        MagicSchool school = new MagicSchool("Magic school", 70, 5);
        NorthSpirit spirit = new NorthSpirit("Boreas", Gender.MALE, 1000);
        school.addCharacter(spirit);
        school.runActivities();
        assertEquals(ONE_ACTIVITY, spirit.getMagic());
    }

    @Test
    @DisplayName("Dans une boutique de jouets, on se divertit")
    void toyShop_makesEntertainersHaveFun() throws VillageException {
        ToyShop toyShop = new ToyShop("Toy shop", 40, 5);
        Elf elf = new Elf("Pipo", Gender.MALE, 120);
        PostalElf postalElf = new PostalElf("Lettie", Gender.FEMALE, 90);
        toyShop.addCharacter(elf);
        toyShop.addCharacter(postalElf);
        toyShop.runActivities();
        assertEquals(ONE_ACTIVITY, elf.getMagic());
        assertEquals(Character.INITIAL_MAGIC, postalElf.getMagic());
    }

    @Test
    @DisplayName("Sur une aire de jeux, on se divertit ou on se comporte en être fantastique")
    void playground_funOrFantastic() throws VillageException {
        Playground playground = new Playground("Playground", 200, 5);
        Elf elf = new Elf("Pipo", Gender.MALE, 120);
        NorthSpirit spirit = new NorthSpirit("Boreas", Gender.MALE, 1000);
        playground.addCharacter(elf);
        playground.addCharacter(spirit);
        playground.runActivities();
        assertEquals(ONE_ACTIVITY, elf.getMagic());
        assertEquals(ONE_ACTIVITY, spirit.getMagic());
    }

    @Test
    @DisplayName("Une aire de jeux se salit deux fois plus vite")
    void playground_getsDirtyTwiceAsFast() {
        Playground playground = new Playground("Playground", 200, 5);
        assertTrue(playground.isOutdoor());
        playground.getDirty();
        assertEquals(Cleanliness.BAD, playground.getCleanliness());
    }

    @Test
    @DisplayName("Dans un dortoir, les humanoïdes se reposent, les enfants aussi")
    void dormitory_makesHumanoidsRest() throws VillageException {
        Dormitory dormitory = new Dormitory("Chalet", 50, 5, Gender.FEMALE);
        PostalElf postalElf = new PostalElf("Lettie", Gender.FEMALE, 90);
        VisitingChild child = new VisitingChild("Lea", Gender.FEMALE, 8);
        postalElf.increaseFatigue(40);
        child.increaseFatigue(40);
        dormitory.addCharacter(postalElf);
        dormitory.addCharacter(child);
        dormitory.runActivities();
        assertTrue(postalElf.isResting());
        assertEquals(40 - Building.REST_RECOVERY, postalElf.getFatigue());
        assertEquals(40 - Building.REST_RECOVERY, child.getFatigue());
        assertEquals(Gender.FEMALE, dormitory.getGender());
    }

    @Test
    @DisplayName("Dans un enclos, les créatures se reposent, une seule espèce à la fois")
    void enclosure_makesCreaturesRest() throws VillageException {
        Enclosure enclosure = new Enclosure("Enclosure", 100, 5, false);
        Reindeer reindeer = new Reindeer("Rudolph", Gender.MALE, 8);
        reindeer.increaseFatigue(20);
        enclosure.addCharacter(reindeer);
        assertTrue(enclosure.accepts(new Reindeer("Dasher", Gender.FEMALE, 5)));
        assertFalse(enclosure.accepts(new NorthSpirit("Boreas", Gender.MALE, 1000)));
        enclosure.runActivities();
        assertEquals(20 - Building.REST_RECOVERY, reindeer.getFatigue());
    }

    @Test
    @DisplayName("Dans une confiserie, les personnages affamés mangent la nourriture de la réserve")
    void candyShop_feedsWithStorehouseFood() throws VillageException {
        Storehouse storehouse = new Storehouse("Storehouse");
        CandyShop candyShop = new CandyShop("Candy shop", 40, 5, storehouse);
        Reindeer hungry = new Reindeer("Rudolph", Gender.MALE, 8);
        Reindeer full = new Reindeer("Dasher", Gender.FEMALE, 5);
        hungry.increaseHunger(30);
        candyShop.addCharacter(hungry);
        candyShop.addCharacter(full);

        candyShop.runActivities();
        assertEquals(30, hungry.getHunger());

        storehouse.add(Food.HOT_CHOCOLATE, 1);
        candyShop.runActivities();
        assertEquals(30 - Food.HOT_CHOCOLATE.getNutritionalValue(), hungry.getHunger());
        assertEquals(0, storehouse.getQuantity(Food.HOT_CHOCOLATE));
    }

    @Test
    @DisplayName("Un bonhomme de neige fond après 6 tours en intérieur et quitte le bâtiment")
    void snowman_meltsIndoorsAndIsRemoved() throws VillageException {
        MagicSchool school = new MagicSchool("Magic school", 70, 5);
        LivingSnowman snowman = new LivingSnowman("Olaf", Gender.MALE, 2);
        school.addCharacter(snowman);
        for (int turn = 1; turn < LivingSnowman.MELT_THRESHOLD; turn++) {
            assertTrue(school.runActivities().isEmpty());
        }
        List<String> events = school.runActivities();
        assertEquals(List.of("Olaf melted in Magic school."), events);
        assertTrue(school.isEmpty());
    }

    @Test
    @DisplayName("Dehors, un bonhomme de neige ne fond pas")
    void snowman_doesNotMeltOutdoors() throws VillageException {
        Playground playground = new Playground("Playground", 200, 5);
        LivingSnowman snowman = new LivingSnowman("Olaf", Gender.MALE, 2);
        playground.addCharacter(snowman);
        for (int turn = 0; turn < 2 * LivingSnowman.MELT_THRESHOLD; turn++) {
            playground.runActivities();
            snowman.recover(Character.MAX_GAUGE);
        }
        assertFalse(snowman.isMelted());
        assertEquals(1, playground.getNumberOfCharacters());
    }
}

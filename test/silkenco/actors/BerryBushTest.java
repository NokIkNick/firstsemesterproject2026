package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;

public class BerryBushTest {
    World world;
    BerryBush bush;

    @BeforeEach
    public void setup(){
        world = new World(3);
        bush = new BerryBush();
        world.setTile(new Location(1, 1), bush);
    }

    @Test
    public void bushStartsWithBerries(){
        assertTrue(bush.hasBerries());
    }

    @Test
    public void eatingGivesHungerAndRemovesBerries(){
        int hunger = bush.eat();

        assertEquals(bush.getHungerToReplenish(), hunger);
        assertEquals(10, hunger);
        assertFalse(bush.hasBerries());
    }

    @Test
    public void eatingEmptyBushThrows(){
        bush.eat();

        //Kan ikke spise bær der ikke er der.
        assertThrows(RuntimeException.class, () -> bush.eat());
    }

    @Test
    public void berriesGrowBack(){
        bush.eat();

        //19 ture, stadig ingen bær.
        for (int i = 0; i < 19; i++) {
            bush.act(world);
        }
        assertFalse(bush.hasBerries());

        //Tur 20, bærrene er tilbage.
        bush.act(world);
        assertTrue(bush.hasBerries());
    }

    @Test
    public void bushWithBerriesStaysTheSame(){
        //Mange ture, den mister ikke sine bær af sig selv.
        for (int i = 0; i < 50; i++) {
            bush.act(world);
        }

        assertTrue(bush.hasBerries());
    }

    @Test
    public void berriesCanBeEatenAgainAfterGrowing(){
        bush.eat();
        for (int i = 0; i < 20; i++) {
            bush.act(world);
        }

        bush.eat();

        //Og så skal den gro igen fra start.
        for (int i = 0; i < 19; i++) {
            bush.act(world);
        }
        assertFalse(bush.hasBerries());
    }

    @Test
    public void displayInformation(){
        assertEquals("bush-berries", bush.getInformation().getImageKey());

        //Tom busk har et andet billede.
        bush.eat();
        assertEquals("bush", bush.getInformation().getImageKey());
    }
}

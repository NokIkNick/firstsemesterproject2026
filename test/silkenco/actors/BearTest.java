package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.enums.AnimalState;

public class BearTest {
    World world;

    @BeforeEach
    public void setup(){
        world = new World(7);
    }

    //Bear er abstrakt, så vi tester med en AdultBear der har et territorie.
    private AdultBear placeBear(Location location, int range){
        AdultBear bear = new AdultBear(false);
        bear.setTerritory(new Territory(location, bear, range, world));
        world.setTile(location, bear);
        return bear;
    }

    @Test
    public void bearDiesOfHunger(){
        Bear bear = placeBear(new Location(3, 3), 1);

        bear.setHunger(0);
        bear.act(world);

        assertFalse(world.contains(bear));
        assertFalse(bear.isAlive());
    }

    @Test
    public void bearDiesOfOldAge(){
        Bear bear = placeBear(new Location(3, 3), 1);

        //Præcis max alder er stadig ok.
        bear.setAge(bear.getMaxAge());
        bear.act(world);
        assertTrue(world.contains(bear));

        //Nu er den for gammel.
        bear.act(world);
        assertFalse(world.contains(bear));
    }

    @Test
    public void bearGetsHungrier(){
        Bear bear = placeBear(new Location(3, 3), 1);

        bear.act(world);

        assertEquals(99, bear.getHunger());
    }

    @Test
    public void bearSleepsAtNight(){
        Bear bear = placeBear(new Location(3, 3), 1);
        world.setNight();

        //Træt bjørn.
        bear.currentEnergy = 20;
        bear.act(world);

        //Den sover, har fået energien tilbage og har ikke flyttet sig.
        assertEquals(AnimalState.SLEEPING, bear.getCurrentState());
        assertEquals(bear.getMaxEnergy(), bear.currentEnergy);
        assertEquals(new Location(3, 3), world.getLocation(bear));
    }

    @Test
    public void bearWakesUpInTheMorning(){
        Bear bear = placeBear(new Location(3, 3), 1);
        world.setNight();
        bear.act(world);

        world.setDay();
        bear.act(world);

        //Tilbage til det den lavede før den faldt i søvn.
        assertEquals(AnimalState.ROAMING, bear.getCurrentState());
    }

    @Test
    public void bearStaysInTerritory(){
        Bear bear = placeBear(new Location(3, 3), 1);

        //Mange ture, den må aldrig gå udenfor sit territorie.
        for (int i = 0; i < 30; i++) {
            bear.act(world);
            assertTrue(bear.getTerritory().isInTerritory(world, bear));
        }
    }

    @Test
    public void bearCannotMoveWhenSurrounded(){
        Bear bear = placeBear(new Location(3, 3), 1);

        //Fylder alle felter omkring bjørnen med ådsler.
        for (Location l : world.getSurroundingTiles(new Location(3, 3))) {
            world.setTile(l, new Carcass(20, false));
        }

        bear.act(world);

        assertEquals(new Location(3, 3), world.getLocation(bear));
    }

    @Test
    public void fightingStrength(){
        Bear bear = placeBear(new Location(3, 3), 1);

        //Sulten + energi + liv, alle starter på 100.
        assertEquals(300, bear.getFightingStrength());

        bear.setHunger(50);
        assertEquals(250, bear.getFightingStrength());
    }
}

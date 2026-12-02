package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;

public class MushroomTest {
    Mushroom mushroom;
    World world;

    @BeforeEach 
    public void setup(){
        world = new World(2);
        mushroom = new Mushroom(100);
        world.setTile(new Location(1, 1), mushroom);
    }

    @Test 
    public void mushroomDecays(){
        assertTrue(world.contains(mushroom));
        for(int i = 0; i<100; i++){
            mushroom.act(world);
        }
        assertFalse(world.contains(mushroom));
    }

    @Test 
    public void mushroomSpreads(){
        Carcass carcass = new Carcass(35, false);
        world.setTile(new Location(0, 0), carcass);
        assertFalse(carcass.isInfected());
        mushroom.act(world);
        assertTrue(carcass.isInfected());
    }
}

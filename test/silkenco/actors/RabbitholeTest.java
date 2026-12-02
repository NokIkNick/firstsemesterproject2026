package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.nonblocking.Entrancehole;
import silkenco.nonblocking.Rabbithole;
import silkenco.util.Locator;

public class RabbitholeTest {
    Rabbithole rabbithole;
    World world;
    
    @BeforeEach 
    public void setup(){
        rabbithole = new Rabbithole();
        world = new World(2);
    }

    @Test 
    public void rabbitholeMakesAnEntrance(){
        assertNull(Locator.locateAll(world, Entrancehole.class));
        rabbithole.makeEntrance(new Location(1, 1), world);
        assertNotNull(Locator.locateAll(world, Entrancehole.class));
    }

    @Test 
    public void EntranceMadeOnGrass(){
        Grass grass = new Grass();
        world.setTile(new Location(1, 1), grass);
        rabbithole.makeEntrance(new Location(1, 1), world);
        assertNotNull(Locator.locateAll(world, Entrancehole.class));
    }

    @Test
    public void rabbitholeMakesARandomEntrance(){
        assertNull(Locator.locateAll(world, Entrancehole.class));
        //range does not matter, as no tiles are further away than 1
        rabbithole.makeRanEntrance(new Location(1, 1), world,1);
        assertNotNull(Locator.locateAll(world, Entrancehole.class));
    }

    @Test 
    public void EntranceIsRemoved(){
        rabbithole.makeEntrance(new Location(1, 1), world);
        assertFalse(rabbithole.getEntrances().isEmpty());
        Entrancehole entrancehole = (Entrancehole) world.getTile(new Location(1, 1));
        rabbithole.removeEntrance(entrancehole);
        assertTrue(rabbithole.getEntrances().isEmpty());
    }
}

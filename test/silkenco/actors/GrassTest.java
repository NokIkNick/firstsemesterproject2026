package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.util.Locator;

public class GrassTest {
    World world;
    Grass grass;
    @BeforeEach 
    public void setup(){
        world = new World(2);
        grass = new Grass();
        world.setTile(new Location(1,1), grass);
    }

    @Test 
    public void GrassSpreads(){
        for(int i = 0; i<25; i++){
            grass.act(world);
        }
        world.remove(grass);
        //if the grass has spread, there will be grass in the world after the initial grass is removed.
        assertNotNull(Locator.locateAll(world, Grass.class));
        
    }
}

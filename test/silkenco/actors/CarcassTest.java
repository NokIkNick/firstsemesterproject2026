package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.util.Locator;
public class CarcassTest {
    World world;
    Carcass carcass;

    @BeforeEach 
    public void setup(){
        world = new World(2);
        carcass = new Carcass(35, false);
        world.setTile(new Location(1,1), carcass);
    }

    @Test 
    public void carcassStartsNotInfected(){
        assertFalse(carcass.isInfected());
    }

    @Test 
    public void carcassGetsInfected(){
        assertFalse(carcass.isInfected());
        carcass.infect();
        assertTrue(carcass.isInfected());
    }

    @Test 
    public void carcassDecays(){
        //when not infected, a carcass decays in 60 steps
        assertTrue(world.contains(carcass));
        for(int i = 0; i<60; i++){
            carcass.act(world);
        }
        assertFalse(world.contains(carcass));
    }


    @Test 
    public void infectedCarcassDecays(){
        carcass.infect();
        assertTrue(world.contains(carcass));
        //an infected carcass decays three times as fast
        for(int i = 0; i<20; i++){
            carcass.act(world);
        }
        assertFalse(world.contains(carcass));
    }

    @Test 
    public void carcassMakesAMushroom(){
        carcass.infect();
        //locateAll return null if no objects of the given class are present
        assertNull(Locator.locateAll(world,Mushroom.class));

        assertTrue(world.contains(carcass));
        for(int i = 0; i<20; i++){
            carcass.act(world);
        }
        
        assertNotNull(Locator.locateAll(world,Mushroom.class));
    }   
}

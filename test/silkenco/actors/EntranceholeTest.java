package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.nonblocking.Entrancehole;
import silkenco.nonblocking.Rabbithole;

public class EntranceholeTest{
    World world;
    Rabbithole rabbithole;
    Entrancehole entrancehole;

    @BeforeEach 
    public void setup(){
        rabbithole = new Rabbithole();
        world = new World(2);
        rabbithole.makeEntrance(new Location(1, 1), world);
        entrancehole = (Entrancehole) world.getTile(new Location(1, 1)); //TODO se på downcasting!!
    }

    @Test 
    public void RabbitEntersHole(){
        AdultRabbit rabbit = new AdultRabbit(false);
        //place rabbit on entrancehole
        world.setTile(new Location(1,1), rabbit);
        assertTrue(world.isOnTile(rabbit));

        entrancehole.Enter(rabbit, world);

        assertFalse(world.isOnTile(rabbit));
    }

    @Test 
    public void RabbitLeavesHole(){
        //having a rabbit enter the hole
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(1,1), rabbit);
        entrancehole.Enter(rabbit, world);

        //leaving the hole
        entrancehole.leave(rabbit, world);

        assertTrue(world.isOnTile(rabbit));
    }

    @Test 
    public void EntranceholeDeteriorates(){
        assertTrue(world.contains(entrancehole));
        for(int i = 0; i<20; i++){
            entrancehole.act(world);
        }
        assertFalse(world.contains(entrancehole));
    }

    @Test 
    public void EntranceholeDoesntDeteriorate(){
        //an entrancehole with a rabbit inside should not deteriorate, so the rabbit cannot get trapped.
        //having a rabbit enter the hole
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(1,1), rabbit);
        entrancehole.Enter(rabbit, world);
        assertTrue(world.contains(entrancehole));
        //will normally cause the hole to deteriorate
        for(int i = 0; i<20; i++){
            entrancehole.act(world);
        }
        assertTrue(world.contains(entrancehole));
    }

    @Test 
    public void DeteriorationTimerReset(){
        //Deterioration timer should reset when a rabbit enters or leaves the hole.
        assertTrue(world.contains(entrancehole));
        for(int i = 0; i<15; i++){
            entrancehole.act(world);
        }
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(1,1), rabbit);
        entrancehole.Enter(rabbit, world);
        assertTrue(world.contains(entrancehole));
        //timer should now be reset
        for(int i = 0; i<15; i++){
            entrancehole.act(world);
        }
        assertTrue(world.contains(entrancehole));
        entrancehole.leave(rabbit,world);
        //timer should again be reset
        for(int i = 0; i<15; i++){
            entrancehole.act(world);
        }
        assertTrue(world.contains(entrancehole));
    }


}
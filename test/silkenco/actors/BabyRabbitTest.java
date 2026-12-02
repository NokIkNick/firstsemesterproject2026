package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.nonblocking.Rabbithole;

public class BabyRabbitTest {
    World world;

    @BeforeEach
    public void setup(){
        world = new World(4);
    }

    @Test
    public void babyRabbitGrowsUp(){
        BabyRabbit babyRabbit = new BabyRabbit(false);
        world.setTile(new Location(0, 0), babyRabbit);
        world.setCurrentLocation(world.getLocation(babyRabbit));

        babyRabbit.act(world);

        assertInstanceOf(BabyRabbit.class, babyRabbit);

        Location prevLocation = new Location(0, 0);
        for (int i = 0; i < 9; i++) {
            babyRabbit.act(world);
            prevLocation = world.getLocation(babyRabbit);
            world.setCurrentLocation(prevLocation);
        }

        Object rabbit = world.getTile(prevLocation);
        assertInstanceOf(BabyRabbit.class, rabbit);

        //Baby vokser up.
        babyRabbit.act(world);

        Set<Location> surroundingTiles = world.getSurroundingTiles(new Location(0,0), 4);
        //getSurroundingTiles tager ikke midten med, og babyen kan godt være endt på (0,0) igen.
        surroundingTiles.add(new Location(0, 0));
        Set<AdultRabbit> surroundingRabbits = world.getAll(AdultRabbit.class, surroundingTiles);
        Object adult = surroundingRabbits.toArray()[0];

        assertNotNull(adult);
        assertInstanceOf(AdultRabbit.class, adult);

        //Babyen er væk fra verden.
        assertFalse(world.contains(babyRabbit));
    }

    @Test
    public void grownRabbitKeepsHomeAndLocation(){
        BabyRabbit babyRabbit = new BabyRabbit(false);
        Rabbithole hole = new Rabbithole();
        Location location = new Location(2, 2);
        world.setTile(location, babyRabbit);
        world.setCurrentLocation(location);
        babyRabbit.setHome(hole);

        //Gammel nok til at vokse op.
        babyRabbit.setAge(10);
        babyRabbit.act(world);

        //Den voksne står samme sted og har samme hjem.
        Object adult = world.getTile(location);
        assertInstanceOf(AdultRabbit.class, adult);
        assertSame(hole, ((AdultRabbit) adult).homeHole);
    }

    @Test
    public void babyRabbitDoesNotDig(){
        BabyRabbit babyRabbit = new BabyRabbit(false);
        Location location = new Location(0, 0);
        world.setTile(location, babyRabbit);
        world.setCurrentLocation(location);

        babyRabbit.act(world);

        //Kun voksne graver huller.
        assertFalse(world.containsNonBlocking(location));
    }
}

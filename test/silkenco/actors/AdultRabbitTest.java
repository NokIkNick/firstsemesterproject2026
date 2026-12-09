package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.nonblocking.Entrancehole;
import silkenco.nonblocking.Rabbithole;
import silkenco.util.Locator;

public class AdultRabbitTest {
    World world;

    @BeforeEach
    public void setup(){
        world = new World(2);
    }

    @Test
    public void adultRabbitDigsAHole(){
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(0, 0), rabbit);
        world.setCurrentLocation(world.getLocation(rabbit));

        //Rabbits digs holes on their first act
        rabbit.act(world);

        //Get the rabbithole.
        Object entrance = world.getNonBlocking(new Location(0, 0));

        assertNotNull(entrance);
        assertInstanceOf(Entrancehole.class, entrance);

        //Hullet er blevet kaninens hjem.
        assertTrue(rabbit.homeHole.getEntrances().contains(entrance));
    }

    @Test
    public void adultRabbitOnlyDigsOnce(){
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(0, 0), rabbit);
        world.setCurrentLocation(world.getLocation(rabbit));

        rabbit.act(world);
        Rabbithole firstHole = rabbit.homeHole;

        //Den har allerede et hjem, så den graver ikke igen.
        world.setCurrentLocation(world.getLocation(rabbit));
        rabbit.act(world);

        assertSame(firstHole, rabbit.homeHole);
        assertEquals(1, firstHole.getEntrances().size());
    }

    @Test
    public void adultRabbitReproduces(){
        AdultRabbit rabbit = new AdultRabbit(false);
        AdultRabbit rabbit2 = new AdultRabbit(false);

        world.setTile(new Location(0, 0), rabbit);
        world.setTile(new Location(1, 0), rabbit2);

        //Current location skal sættes før hver kanin acter, ellers flytter rabbit2 rundt fra rabbit sin plads.
        for (int i = 0; i < 10; i++) {
            world.setCurrentLocation(world.getLocation(rabbit));
            rabbit.act(world);
            world.setCurrentLocation(world.getLocation(rabbit2));
            rabbit2.act(world);
        }

        Set<Location> surroundingTiles = world.getSurroundingTiles(world.getLocation(rabbit), 4);
        Set<BabyRabbit> surroundingRabbits = world.getAll(BabyRabbit.class, surroundingTiles);
        Object baby = surroundingRabbits.toArray()[0];

        assertNotNull(baby);
        assertInstanceOf(BabyRabbit.class, baby);

    }

    @Test
    public void reproduceResetsTimersAndGivesBabyAHome(){
        AdultRabbit rabbit = new AdultRabbit(false);
        AdultRabbit mate = new AdultRabbit(false);
        Rabbithole hole = new Rabbithole();
        rabbit.setHome(hole);

        world.setTile(new Location(0, 0), rabbit);
        world.setTile(new Location(1, 0), mate);

        rabbit.reproduce(world, mate);

        //Begge forældre skal vente før de kan igen.
        assertEquals(15, rabbit.getReproductionTimer());
        assertEquals(15, mate.getReproductionTimer());

        //Der er kommet præcis én baby, og den bor samme sted som forælderen.
        Set<BabyRabbit> babies = world.getAll(BabyRabbit.class, world.getSurroundingTiles(new Location(0, 0)));
        assertEquals(1, babies.size());
        assertSame(hole, babies.iterator().next().homeHole);
    }

    @Test
    public void noRoomToReproduce(){
        AdultRabbit rabbit = new AdultRabbit(false);
        AdultRabbit mate = new AdultRabbit(false);

        //Fylder hele verden op med kaniner.
        world.setTile(new Location(0, 0), rabbit);
        world.setTile(new Location(1, 0), mate);
        world.setTile(new Location(0, 1), new AdultRabbit(false));
        world.setTile(new Location(1, 1), new AdultRabbit(false));

        rabbit.reproduce(world, mate);

        //Ingen baby, og timerne bliver ikke nulstillet.
        assertTrue(world.getAll(BabyRabbit.class, world.getSurroundingTiles(new Location(0, 0))).isEmpty());
        assertEquals(0, rabbit.getReproductionTimer());
        assertEquals(0, mate.getReproductionTimer());
    }

    @Test
    public void detectMateFindsReadyRabbit(){
        AdultRabbit rabbit = new AdultRabbit(false);
        AdultRabbit mate = new AdultRabbit(false);
        world.setTile(new Location(0, 0), rabbit);
        world.setTile(new Location(1, 1), mate);

        assertSame(mate, rabbit.detectMate(world));
    }

    @Test
    public void detectMateIgnoresRabbitThatIsNotReady(){
        AdultRabbit rabbit = new AdultRabbit(false);
        AdultRabbit mate = new AdultRabbit(false);
        world.setTile(new Location(0, 0), rabbit);
        world.setTile(new Location(1, 1), mate);

        //Mate har lige fået unger.
        mate.resetReproductionTimer();

        assertNull(rabbit.detectMate(world));
    }

    @Test
    public void adultRabbitDoesNotMateInsideHole(){
        AdultRabbit rabbit = new AdultRabbit(false);
        AdultRabbit mate = new AdultRabbit(false);
        world.setTile(new Location(0, 0), rabbit);
        world.setTile(new Location(1, 0), mate);
        world.setCurrentLocation(world.getLocation(rabbit));

        //Om natten går kaninen ned i sit hul i stedet for at parre sig.
        world.setNight();
        rabbit.act(world);

        assertFalse(world.isOnTile(rabbit));
        assertEquals(0, rabbit.getReproductionTimer());
        assertTrue(world.getAll(BabyRabbit.class, world.getSurroundingTiles(new Location(0, 0))).isEmpty());
    }

    @Test
    public void deadRabbitStopsActing(){
        AdultRabbit rabbit = new AdultRabbit(false);
        AdultRabbit mate = new AdultRabbit(false);
        world.setTile(new Location(0, 0), rabbit);
        world.setTile(new Location(1, 0), mate);
        world.setCurrentLocation(world.getLocation(rabbit));

        //Kaninen dør af sult, og må ikke parre sig bagefter.
        rabbit.setHunger(0);
        rabbit.act(world);

        assertFalse(world.contains(rabbit));
        assertEquals(0, mate.getReproductionTimer());
    }

    @Test
    public void rabbitLeavesACarcass(){
       AdultRabbit rabbit = new AdultRabbit(false);
       world.setTile(new Location(0, 0), rabbit);
       rabbit.die(world);
       assertNotNull(Locator.locateAll(world, Carcass.class)); 
    }

}

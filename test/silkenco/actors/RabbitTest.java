package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.enums.AnimalState;
import silkenco.nonblocking.Rabbithole;

public class RabbitTest {
    World world;


    @BeforeEach
    public void setup(){
        world = new World(5);
    }

    @Test
    public void rabbitMoves(){
        Rabbit rabbit = new AdultRabbit(false);
        Location currentLocation = new Location(0, 0);

        world.setTile(currentLocation, rabbit);
        world.setCurrentLocation(currentLocation);

        //Simuler movement.
        rabbit.act(world);

        //Hullet den graver bliver liggende, så vi tjekker kun at der ikke står en kanin på feltet.
        assertTrue(world.isTileEmpty(currentLocation));
        assertNotNull(currentLocation);
        assertNotEquals(world.getLocation(rabbit), currentLocation);
    }

    @Test
    public void rabbitDiesOfOldAge(){
        Rabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(0, 0), rabbit);

        //Spring frem til max alder, ellers dør den af sult før den bliver gammel.
        rabbit.setAge(rabbit.getMaxAge());

        world.setCurrentLocation(world.getLocation(rabbit));
        rabbit.act(world);

        //Rabbit er stadigvæk i live.
        assertTrue(world.contains(rabbit));

        Location lastLocation = world.getLocation(rabbit);
        world.setCurrentLocation(lastLocation);
        rabbit.act(world);

        //Rabbit er død.
        assertFalse(world.contains(rabbit));
        assertFalse(rabbit.isAlive());

        //Den døde udenfor, så der skal ligge et ådsel.
        assertInstanceOf(Carcass.class, world.getTile(lastLocation));
    }

    @Test
    public void rabbitdiesOfHunger(){
        Rabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(0, 0), rabbit);

        world.setCurrentLocation(world.getLocation(rabbit));
        rabbit.act(world);

        //Rabbit er i live.
        assertTrue(world.contains(rabbit));

        rabbit.setHunger(-1);

        world.setCurrentLocation(world.getLocation(rabbit));
        rabbit.act(world);

        //Rabbit burde være død.
        assertFalse(world.contains(rabbit));


    }

    @Test
    public void rabbitEatsGrass(){
        //Baby så den ikke graver græsset væk.
        Rabbit rabbit = new BabyRabbit(false);
        Grass grass = new Grass();
        world.setTile(new Location(0, 0), rabbit);
        world.setTile(new Location(0, 0), grass);
        world.setCurrentLocation(world.getLocation(rabbit));

        //Sulten kanin.
        rabbit.setHunger(50);
        rabbit.act(world);

        //Græsset er spist og kaninen er mæt igen (minus det den bruger på en tur).
        assertFalse(world.contains(grass));
        assertEquals(96, rabbit.getHunger());
    }

    @Test
    public void rabbitMovesTowardsGrass(){
        Rabbit rabbit = new BabyRabbit(false);
        world.setTile(new Location(0, 0), rabbit);
        world.setTile(new Location(3, 3), new Grass());
        world.setCurrentLocation(world.getLocation(rabbit));

        rabbit.setHunger(50);
        rabbit.act(world);

        //Et skridt diagonalt mod græsset.
        assertEquals(new Location(1, 1), world.getLocation(rabbit));
    }

    @Test
    public void rabbitWandersWhenThereIsNoGrass(){
        Rabbit rabbit = new BabyRabbit(false);
        Location start = new Location(2, 2);
        world.setTile(start, rabbit);
        world.setCurrentLocation(start);

        //Sulten, men intet græs i verden.
        rabbit.setHunger(50);
        rabbit.act(world);

        assertNotEquals(start, world.getLocation(rabbit));
    }

    @Test
    public void rabbitGoesHomeAtNight(){
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(0, 0), rabbit);
        world.setCurrentLocation(world.getLocation(rabbit));
        world.setNight();

        //Graver hul og går ned i det med det samme, da den står på indgangen.
        rabbit.act(world);

        assertTrue(world.contains(rabbit));
        assertFalse(world.isOnTile(rabbit));
        assertEquals(AnimalState.HOME, rabbit.getCurrentState());
        assertTrue(rabbit.homeHole.getRabbits().contains(rabbit));
    }

    @Test
    public void rabbitSleepsAndLeavesInTheMorning(){
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(0, 0), rabbit);
        world.setCurrentLocation(world.getLocation(rabbit));
        world.setNight();

        //Går hjem.
        rabbit.act(world);

        //Sover om natten og får energien tilbage.
        rabbit.currentEnergy = 20;
        rabbit.act(world);
        assertEquals(AnimalState.SLEEPING, rabbit.getCurrentState());
        assertEquals(rabbit.getMaxEnergy(), rabbit.currentEnergy);

        //Morgen, kaninen vågner og går ud af hullet igen.
        world.setDay();
        rabbit.act(world);

        assertEquals(AnimalState.ROAMING, rabbit.getCurrentState());
        assertEquals(new Location(0, 0), world.getLocation(rabbit));
        assertFalse(rabbit.homeHole.getRabbits().contains(rabbit));
    }

    @Test
    public void rabbitDiesInHoleWithoutCarcass(){
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(0, 0), rabbit);
        world.setCurrentLocation(world.getLocation(rabbit));
        world.setNight();

        //Går hjem.
        rabbit.act(world);
        Rabbithole hole = rabbit.homeHole;

        //Dør af sult i hullet.
        rabbit.setHunger(0);
        rabbit.act(world);

        assertFalse(world.contains(rabbit));
        assertFalse(hole.getRabbits().contains(rabbit));

        //Ingen ådsel, da den døde inde i hullet.
        for (Object entity : world.getEntities().keySet()) {
            assertFalse(entity instanceof Carcass);
        }
    }

    @Test
    public void rabbitForgetsHomeWithoutEntrances(){
        Rabbit rabbit = new BabyRabbit(false);
        world.setTile(new Location(0, 0), rabbit);
        world.setCurrentLocation(world.getLocation(rabbit));

        //Et hul uden nogen indgange.
        rabbit.setHome(new Rabbithole());
        rabbit.act(world);

        assertNull(rabbit.homeHole);
    }
}

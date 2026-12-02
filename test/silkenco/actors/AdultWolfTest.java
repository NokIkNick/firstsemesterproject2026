package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;

import silkenco.enums.AnimalState;

public class AdultWolfTest {
    World world;
    WolfPack pack;

    @BeforeEach
    public void setup(){
        world = new World(5);
        pack = new WolfPack();
    }

    @Test
    public void adultWolfDiesOfHunger(){
        AdultWolf wolf = new AdultWolf(pack, false);

        world.setTile(new Location(0, 0), wolf);
        //udgangspunkt placering
        world.setCurrentLocation(world.getLocation(wolf));

        wolf.setHunger(0);
        wolf.act(world);

        assertTrue(!world.contains(wolf));
        assertTrue(!pack.getMembers().contains(wolf));
    }

    @Test
    public void adultWolfFollowsAlpha(){
        AdultWolf alpha = new AdultWolf(pack, false);
        AdultWolf wolf = new AdultWolf(pack, false);

        world.setTile(new Location(0, 0), alpha);
        world.setTile(new Location(3, 3), wolf);

        world.setCurrentLocation(world.getLocation(wolf));

        wolf.followPack(world);

        Location location = world.getLocation(wolf);

        assertTrue(location.getX() == 2);
        assertTrue(location.getY() == 2);
}

@Test
    public void adultWolfFindsRabbit(){
        AdultWolf wolf = new AdultWolf(pack, false);
        AdultRabbit rabbit = new AdultRabbit(false);

        world.setTile(new Location(0, 0), wolf);
        world.setTile(new Location(3, 3), rabbit);

        world.setCurrentLocation(world.getLocation(wolf));

        wolf.hunt(world);

        assertTrue(pack.getTarget() == rabbit);
}
@Test
public void adultWolfMovesTowardsRabbit(){
    AdultWolf wolf = new AdultWolf(pack, false);
    AdultRabbit rabbit = new AdultRabbit(false);

    world.setTile(new Location(0, 0), wolf);
    world.setTile(new Location(3, 3), rabbit);

    world.setCurrentLocation(world.getLocation(wolf));

    wolf.hunt(world);
    wolf.hunt(world);

    Location location = world.getLocation(wolf);
    
    assertTrue(location.getX() == 1);
    assertTrue(location.getY() == 1);
}

@Test
public void adultWolfEatsRabbit(){
    AdultWolf wolf = new AdultWolf(pack, false);
    AdultRabbit rabbit = new AdultRabbit(false);
    //spawn
    world.setTile(new Location(0, 0), wolf);
    world.setTile(new Location(1, 1), rabbit);

    world.setCurrentLocation(world.getLocation(wolf));
    //sulten
    wolf.setHunger(30);
    //hunt 
    wolf.hunt(world);
    wolf.hunt(world);
    //er kanin der og er ulv mæt
    assertTrue(!world.contains(rabbit));
    assertTrue(wolf.getHunger() == 100);
    assertTrue(pack.getTarget() == null);
}

@Test
public void adultWolfUsesEnergy(){
    AdultWolf wolf = new AdultWolf(pack, false);

    world.setTile(new Location(0, 0), wolf);
    world.setCurrentLocation(world.getLocation(wolf));

    //check ulvens energi inden dens handling
    assertTrue(wolf.currentEnergy == 100);

    // ulven acter
    wolf.act(world);

    // har ulven brugt 10 energi
    assertTrue(wolf.currentEnergy == 90);
}

@Test
public void adultWolfEnergyDoesNotBecomeNegative(){
    AdultWolf wolf = new AdultWolf(pack, false);

    world.setTile(new Location(0, 0), wolf);
    world.setCurrentLocation(world.getLocation(wolf));

    // træt ulv
    wolf.currentEnergy = 5;

    wolf.act(world);

    //er energi negativ
    assertTrue(wolf.currentEnergy >= 0);
}


@Test
public void adultWolfRegainsEnergyByEating(){
    AdultWolf wolf = new AdultWolf(pack, false);
    AdultRabbit rabbit = new AdultRabbit(false);

    world.setTile(new Location(0, 0), wolf);
    world.setTile(new Location(1, 1), rabbit);

    world.setCurrentLocation(world.getLocation(wolf));

    // ulv er træt og sulten
    wolf.currentEnergy = 20;
    wolf.setHunger(30);

    // Finder kanin
    wolf.hunt(world);

    // spiser kanin
    wolf.hunt(world);

    // checker at ulvens energi er BACK
    assertTrue(wolf.currentEnergy == wolf.getMaxEnergy());
}


@Test 
public void adultWolfRegainsEnergyBySleeping(){
    AdultWolf wolf = new AdultWolf(pack, false);

    world.setTile(new Location(0, 0), wolf);
    world.setCurrentLocation(world.getLocation(wolf));

    wolf.currentState = AnimalState.SLEEPING;

    wolf.act(world);

    assertTrue(wolf.currentEnergy == wolf.getMaxEnergy());
}
}
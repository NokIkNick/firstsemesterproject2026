package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;

import silkenco.enums.AnimalState;
import silkenco.nonblocking.WolfDen;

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

    wolf.currentEnergy = 20;
    wolf.currentState = AnimalState.SLEEPING;

    wolf.act(world);

    assertTrue(wolf.currentEnergy == wolf.getMaxEnergy());
}
@Test
public void alphaWolfBuildsDen(){
    AdultWolf wolf = new AdultWolf(pack, false);
    world.setTile(new Location(2, 2), wolf);
    world.setCurrentLocation(world.getLocation(wolf));

    wolf.act(world);
    assertNotNull(pack.getHome());
}

@Test
public void adultWolfSleepsWhenExhausted(){
    AdultWolf wolf = new AdultWolf(pack, false);
    world.setTile(new Location(0, 0), wolf);
    world.setCurrentLocation(world.getLocation(wolf));
    wolf.currentEnergy = 0;

    wolf.act(world);

    // er ulven selv gået i seng?
    assertTrue(wolf.currentState == AnimalState.SLEEPING);
}
@Test
public void adultWolfEntersDen(){
    AdultWolf wolf = new AdultWolf(pack, false);
    Location location = new Location(2, 2);
    world.setTile(location, wolf);
    world.setCurrentLocation(location);

    WolfDen den = new WolfDen(pack);
    den.makeDen(location, world);
    pack.setHome(den);

    wolf.enterHome(world);

    // ser at ulven er registreret i hulen
    assertTrue(den.getWolves().contains(wolf));
    assertTrue(wolf.currentState == AnimalState.HOME);
    //ser om ulv er i verden på en flise
    assertFalse(world.isOnTile(wolf));
}
@Test
public void adultWolfLeavesDen(){
    AdultWolf wolf = new AdultWolf(pack, false);
    Location location = new Location(2, 2);
    world.setTile(location, wolf);
    world.setCurrentLocation(location);

    WolfDen den = new WolfDen(pack);
    den.makeDen(location, world);
    pack.setHome(den);

    wolf.enterHome(world);
    //er ulv i hule
    assertTrue(den.getWolves().contains(wolf));

    wolf.leaveHome(world);

    //er ulv gået ud igen
    assertFalse(den.getWolves().contains(wolf));
    //er ulv på en flise
    assertTrue(world.isOnTile(wolf));
    //står ulv på hulens ind/udgang
    assertTrue(world.getLocation(wolf).equals(location));
    //er ulv ROAMING
    assertTrue(wolf.currentState == AnimalState.ROAMING);
}
@Test
public void adultWolvesResetReproductionTimer(){
    AdultWolf wolf1 = new AdultWolf(pack, false);
    AdultWolf wolf2 = new AdultWolf(pack, false);

    Location location = new Location(2, 2);
    WolfDen den = new WolfDen(pack);
    den.makeDen(location, world);
    pack.setHome(den);
    // ulv nr. 1 går ind
    world.setTile(location, wolf1);
    world.setCurrentLocation(location);
    wolf1.enterHome(world);
    // ulv nr. 1 går ind
    world.setTile(location, wolf2);
    world.setCurrentLocation(location);
    wolf2.enterHome(world);

    wolf1.reproduce(world, wolf2);
    assertTrue(pack.getMembers().size() == 3);
    assertTrue(pack.getMembers().get(2) instanceof BabyWolf);

    assertEquals(15, wolf1.getReproductionTimer());
    assertEquals(15, wolf2.getReproductionTimer());
}
@Test
public void adultWolfCalculatesFightingStrength(){
    AdultWolf wolf = new AdultWolf(pack, false);

    wolf.hunger = 80;
    wolf.currentEnergy = 60;
    wolf.health = 90;

    assertEquals(230, wolf.getFightingStrength());
}
@Test
public void adultWolvesCannotReproduceWithoutDen(){
    AdultWolf wolf1 = new AdultWolf(pack, false);
    AdultWolf wolf2 = new AdultWolf(pack, false);

    world.setTile(new Location(0, 0), wolf1);
    world.setTile(new Location(1, 0), wolf2);
    world.setCurrentLocation(world.getLocation(wolf1));

    //fjerner hule
    assertNull(pack.getHome());

    wolf1.reproduce(world, wolf2);

    //checker om der er en baby
    assertEquals(2, pack.getMembers().size());
}
}
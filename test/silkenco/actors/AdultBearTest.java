package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.enums.AnimalState;

public class AdultBearTest {
    World world;

    @BeforeEach
    public void setup(){
        world = new World(7);
    }

    //Laver en bjørn med territorie rundt om center, og sætter den på location.
    private AdultBear placeBear(Location center, int range, Location location){
        AdultBear bear = new AdultBear(false);
        bear.setTerritory(new Territory(center, bear, range, world));
        world.setTile(location, bear);
        return bear;
    }

    @Test
    public void bearKillsRabbitInTerritory(){
        AdultBear bear = placeBear(new Location(3, 3), 2, new Location(3, 3));
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(5, 5), rabbit);

        //Går hen til kaninen og dræber den i samme tur.
        bear.act(world);

        assertFalse(rabbit.isAlive());
        assertInstanceOf(Carcass.class, world.getTile(new Location(5, 5)));
        assertEquals(100, bear.getHunger());
    }

    @Test
    public void bearKillsWolfInTerritory(){
        AdultBear bear = placeBear(new Location(3, 3), 1, new Location(3, 3));
        AdultWolf wolf = new AdultWolf(new WolfPack(), false);
        world.setTile(new Location(4, 4), wolf);

        bear.act(world);

        //Ulve er også bytte.
        assertFalse(world.contains(wolf));
    }

    @Test
    public void bearChasesRabbit(){
        AdultBear bear = placeBear(new Location(3, 3), 3, new Location(3, 3));
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(6, 6), rabbit);

        bear.act(world);

        //Et skridt mod kaninen, men ikke tæt nok på endnu.
        assertEquals(AnimalState.HUNTING, bear.getCurrentState());
        assertEquals(new Location(4, 4), world.getLocation(bear));
        assertTrue(rabbit.isAlive());
    }

    @Test
    public void bearEatsBerries(){
        AdultBear bear = placeBear(new Location(3, 3), 2, new Location(3, 3));
        BerryBush bush = new BerryBush();
        world.setTile(new Location(5, 5), bush);

        //Sulten nok til at gide bær.
        bear.setHunger(50);
        bear.act(world);

        //50 - 1 for turen + 10 fra bærrene.
        assertEquals(59, bear.getHunger());
        assertFalse(bush.hasBerries());
        assertEquals(AnimalState.ROAMING, bear.getCurrentState());
    }

    @Test
    public void bearWalksToBushOverSeveralTurns(){
        AdultBear bear = placeBear(new Location(3, 3), 3, new Location(3, 3));
        BerryBush bush = new BerryBush();
        world.setTile(new Location(6, 6), bush);
        bear.setHunger(50);

        //Første tur, busken er for langt væk.
        bear.act(world);
        assertEquals(AnimalState.FORAGING, bear.getCurrentState());
        assertTrue(bush.hasBerries());

        //Anden tur, nu er den fremme og spiser.
        bear.act(world);
        assertFalse(bush.hasBerries());
        assertEquals(AnimalState.ROAMING, bear.getCurrentState());
    }

    @Test
    public void preyInterruptsForaging(){
        AdultBear bear = placeBear(new Location(3, 3), 3, new Location(3, 3));
        world.setTile(new Location(6, 6), new BerryBush());
        bear.setHunger(50);
        bear.act(world);

        //En kanin dukker op mens bjørnen er på vej til busken.
        world.setTile(new Location(0, 6), new AdultRabbit(false));
        bear.act(world);

        assertEquals(AnimalState.HUNTING, bear.getCurrentState());
    }

    @Test
    public void bushEatenWhileForaging(){
        AdultBear bear = placeBear(new Location(3, 3), 3, new Location(3, 3));
        BerryBush bush = new BerryBush();
        world.setTile(new Location(6, 6), bush);
        bear.setHunger(50);
        bear.act(world);

        //Nogen andre når at spise bærrene først.
        bush.eat();
        bear.act(world);

        //Giver op og går rundt igen.
        assertEquals(AnimalState.ROAMING, bear.getCurrentState());
    }

    @Test
    public void fullBearIgnoresBerries(){
        AdultBear bear = placeBear(new Location(3, 3), 2, new Location(3, 3));
        BerryBush bush = new BerryBush();
        world.setTile(new Location(5, 5), bush);

        //Mæt bjørn, der er ikke plads til bær.
        bear.act(world);

        assertTrue(bush.hasBerries());
        assertEquals(AnimalState.ROAMING, bear.getCurrentState());
    }

    @Test
    public void bearIgnoresEmptyBush(){
        AdultBear bear = placeBear(new Location(3, 3), 2, new Location(3, 3));
        BerryBush bush = new BerryBush();
        world.setTile(new Location(5, 5), bush);

        //Busken er allerede spist.
        bush.eat();
        bear.setHunger(50);
        bear.act(world);

        assertEquals(AnimalState.ROAMING, bear.getCurrentState());
        assertEquals(49, bear.getHunger());
    }

    @Test
    public void bearPrefersPreyOverBerries(){
        AdultBear bear = placeBear(new Location(3, 3), 3, new Location(3, 3));
        world.setTile(new Location(4, 3), new BerryBush());
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(6, 6), rabbit);

        bear.setHunger(50);
        bear.act(world);

        //Den jager kaninen i stedet for at spise bær.
        assertEquals(AnimalState.HUNTING, bear.getCurrentState());
        assertEquals(49, bear.getHunger());
    }

    @Test
    public void veryHungryBearHuntsOutsideTerritory(){
        AdultBear bear = placeBear(new Location(1, 1), 1, new Location(1, 1));
        AdultRabbit rabbit = new AdultRabbit(false);
        world.setTile(new Location(5, 5), rabbit);

        //Kaninen er udenfor territoriet, men bjørnen er meget sulten.
        bear.setHunger(10);
        bear.act(world);

        assertEquals(AnimalState.HUNTING, bear.getCurrentState());
        assertEquals(new Location(2, 2), world.getLocation(bear));
    }

    @Test
    public void bearDoesNotLeaveTerritoryWhenNotHungry(){
        AdultBear bear = placeBear(new Location(1, 1), 1, new Location(1, 1));
        world.setTile(new Location(5, 5), new AdultRabbit(false));

        bear.act(world);

        //Ikke sulten nok til at gå udenfor.
        assertEquals(AnimalState.ROAMING, bear.getCurrentState());
        assertTrue(bear.getTerritory().isInTerritory(world, bear));
    }

    @Test
    public void searchOutsideTerritoryWithNoPrey(){
        AdultBear bear = placeBear(new Location(3, 3), 1, new Location(3, 3));

        //Ingen bytte nogen steder.
        assertFalse(bear.searchOutsideTerritory(world));
        assertEquals(AnimalState.ROAMING, bear.getCurrentState());
    }

    @Test
    public void bearGoesHomeWhenTargetIsGone(){
        //Bjørnen står langt fra sit territorie, og har mistet sit bytte.
        AdultBear bear = placeBear(new Location(1, 1), 1, new Location(5, 5));
        bear.setCurrentState(AnimalState.HUNTING);

        bear.act(world);
        assertEquals(AnimalState.HOMEBOUND, bear.getCurrentState());
        assertEquals(new Location(4, 4), world.getLocation(bear));

        //To ture mere, så er den hjemme.
        bear.act(world);
        bear.act(world);
        assertEquals(new Location(2, 2), world.getLocation(bear));

        //Den er i territoriet igen og går tilbage til normal.
        bear.act(world);
        assertEquals(AnimalState.ROAMING, bear.getCurrentState());
    }

    @Test
    public void bearChasesIntruder(){
        AdultBear owner = placeBear(new Location(1, 1), 2, new Location(0, 0));
        //Territorierne overlapper ikke.
        AdultBear intruder = placeBear(new Location(6, 6), 1, new Location(3, 3));

        owner.act(world);

        //Går mod den fremmede bjørn, men er ikke helt fremme.
        assertEquals(AnimalState.DEFENDING, owner.getCurrentState());
        assertEquals(new Location(1, 1), world.getLocation(owner));
        assertTrue(world.contains(intruder));
    }

    @Test
    public void strongerOwnerWinsFight(){
        AdultBear owner = placeBear(new Location(2, 2), 1, new Location(2, 2));
        AdultBear intruder = placeBear(new Location(5, 5), 1, new Location(3, 3));

        //Den fremmede er sulten og derfor svagere.
        intruder.setHunger(50);
        owner.act(world);

        assertFalse(world.contains(intruder));
        assertTrue(world.contains(owner));
        assertEquals(AnimalState.ROAMING, owner.getCurrentState());
    }

    @Test
    public void bearGoesHomeAfterWinningOutsideTerritory(){
        //Ejeren står lige udenfor sit eget territorie, den fremmede står indenfor.
        AdultBear owner = placeBear(new Location(1, 1), 2, new Location(4, 4));
        AdultBear intruder = placeBear(new Location(6, 6), 1, new Location(3, 3));

        intruder.setHunger(50);
        owner.act(world);

        //Vinder kampen og går hjem bagefter.
        assertFalse(world.contains(intruder));
        assertEquals(AnimalState.HOMEBOUND, owner.getCurrentState());
    }

    @Test
    public void strongerIntruderWinsFight(){
        AdultBear owner = placeBear(new Location(2, 2), 1, new Location(2, 2));
        AdultBear intruder = placeBear(new Location(5, 5), 1, new Location(3, 3));

        //Ejeren er sulten og taber.
        owner.setHunger(30);
        owner.act(world);

        assertFalse(world.contains(owner));
        assertTrue(world.contains(intruder));
    }

    @Test
    public void overlappingTerritoriesOneBearDies(){
        AdultBear bear1 = placeBear(new Location(2, 2), 1, new Location(2, 2));
        AdultBear bear2 = placeBear(new Location(3, 3), 1, new Location(3, 3));

        bear1.act(world);

        //Begge har ret til at være der, så vinderen er tilfældig, men kun én overlever.
        assertNotEquals(world.contains(bear1), world.contains(bear2));
    }

    @Test
    public void defendingBearRelaxesWhenIntruderIsGone(){
        AdultBear owner = placeBear(new Location(3, 3), 1, new Location(3, 3));
        owner.setCurrentState(AnimalState.DEFENDING);

        //Ingen fremmede bjørne, så den slapper af igen.
        owner.act(world);

        assertEquals(AnimalState.ROAMING, owner.getCurrentState());
    }

}

package silkenco.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.actors.AdultBear;
import silkenco.actors.AdultRabbit;
import silkenco.actors.AdultWolf;
import silkenco.actors.BerryBush;
import silkenco.actors.Grass;
import silkenco.nonblocking.Entrancehole;
import silkenco.util.io.SpawnInfo;
import silkenco.util.io.WorldInfo;

public class WorldBuilderTest {
    WorldBuilder worldBuilder;
    World world;

    @BeforeEach
    public void setup() {
        worldBuilder = new WorldBuilder();
        world = new World(5);
    }

    @Test
    public void emptyContentReturnsEmptyWorld() {
        World result = worldBuilder.buildWorld(world, new WorldInfo(5, new ArrayList<>()));

        assertSame(world, result);
        assertTrue(result.getEntities().isEmpty());
    }

    @Test
    public void buildWorldPlacesRabbits() {
        WorldInfo info = new WorldInfo(5, List.of(new SpawnInfo("rabbit", 3, 3, null)));

        World result = worldBuilder.buildWorld(world, info);

        assertEquals(3, result.getEntities().size());
        for (Object entity : result.getEntities().keySet()) {
            assertTrue(entity instanceof AdultRabbit);
        }
    }

    @Test
    public void duplicateLinesAreBothSpawned() {
        WorldInfo info = new WorldInfo(5, List.of(
            new SpawnInfo("rabbit", 2, 2, null),
            new SpawnInfo("rabbit", 2, 2, null)));

        World result = worldBuilder.buildWorld(world, info);

        assertEquals(4, result.getEntities().size());
    }

    @Test
    public void rangeMaxIsInclusive() {
        WorldInfo info = new WorldInfo(5, List.of(new SpawnInfo("rabbit", 4, 4, null)));

        assertEquals(4, worldBuilder.buildWorld(world, info).getEntities().size());
    }

    @Test
    public void spawnUsesGivenLocation() {
        Location location = new Location(3, 4);
        WorldInfo info = new WorldInfo(5, List.of(new SpawnInfo("rabbit", 1, 1, location)));

        World result = worldBuilder.buildWorld(world, info);
        Object rabbit = result.getEntities().keySet().iterator().next();

        assertEquals(location, result.getLocation(rabbit));
    }

    @Test
    public void tooManyToFitDoesNotLoopForever() {
        WorldInfo info = new WorldInfo(5, List.of(new SpawnInfo("rabbit", 30, 30, null)));

        World result = assertTimeoutPreemptively(Duration.ofSeconds(2), () -> worldBuilder.buildWorld(world, info));

        assertEquals(25, result.getEntities().size());
    }

    @Test
    public void burrowsArePlaced() {
        WorldInfo info = new WorldInfo(5, List.of(new SpawnInfo("burrow", 3, 3, null)));

        World result = worldBuilder.buildWorld(world, info);

        assertEquals(3, result.getAll(Entrancehole.class, allTiles()).size());
    }

    @Test
    public void unknownTypeIsSkipped() {
        //Wolf er en kendt type nu, så vi bruger noget der ikke findes.
        WorldInfo info = new WorldInfo(5, List.of(new SpawnInfo("dragon", 2, 2, null)));

        assertTrue(worldBuilder.buildWorld(world, info).getEntities().isEmpty());
    }

    @Test
    public void allKnownTypesArePlaced() {
        WorldInfo info = new WorldInfo(5, List.of(
            new SpawnInfo("grass", 1, 1, null),
            new SpawnInfo("wolf", 1, 1, null),
            new SpawnInfo("bear", 1, 1, null),
            new SpawnInfo("bush", 1, 1, null)));

        World result = worldBuilder.buildWorld(world, info);

        //Én af hver.
        assertEquals(1, countNonBlocking(result, Grass.class));
        assertEquals(1, result.getAll(AdultWolf.class, allTiles()).size());
        assertEquals(1, result.getAll(AdultBear.class, allTiles()).size());
        assertEquals(1, result.getAll(BerryBush.class, allTiles()).size());
    }

    @Test
    public void grassCanShareTileWithRabbit() {
        //Verden fyldes helt op med både kaniner og græs.
        WorldInfo info = new WorldInfo(5, List.of(
            new SpawnInfo("rabbit", 25, 25, null),
            new SpawnInfo("grass", 25, 25, null)));

        World result = worldBuilder.buildWorld(world, info);

        assertEquals(50, result.getEntities().size());
        assertEquals(25, countNonBlocking(result, Grass.class));
    }

    @Test
    public void bushIsNotPlacedOnAnimal() {
        //Verden er fuld af kaniner, så der er ikke plads til en busk.
        WorldInfo info = new WorldInfo(5, List.of(
            new SpawnInfo("rabbit", 25, 25, null),
            new SpawnInfo("bush", 1, 1, null)));

        World result = worldBuilder.buildWorld(world, info);

        assertTrue(result.getAll(BerryBush.class, allTiles()).isEmpty());
        assertEquals(25, result.getEntities().size());
    }

    @Test
    public void takenLocationPlacesSomewhereElse() {
        Location location = new Location(3, 4);
        AdultRabbit blocker = new AdultRabbit(false);
        world.setTile(location, blocker);

        WorldInfo info = new WorldInfo(5, List.of(new SpawnInfo("rabbit", 1, 1, location)));
        World result = worldBuilder.buildWorld(world, info);

        //Feltet er optaget, så den nye kanin havner et andet sted.
        assertEquals(2, result.getEntities().size());
        assertSame(blocker, result.getTile(location));
    }

    private int countNonBlocking(World w, Class<?> type) {
        int count = 0;
        for (Location l : allTiles()) {
            if (type.isInstance(w.getNonBlocking(l))) {
                count++;
            }
        }
        return count;
    }

    private Set<Location> allTiles() {
        Set<Location> tiles = new HashSet<>();
        for (int x = 0; x < world.getSize(); x++) {
            for (int y = 0; y < world.getSize(); y++) {
                tiles.add(new Location(x, y));
            }
        }
        return tiles;
    }
}

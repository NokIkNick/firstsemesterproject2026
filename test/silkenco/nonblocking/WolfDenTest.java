package silkenco.nonblocking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import itumulator.world.World;
import itumulator.world.Location;
import silkenco.actors.AdultWolf;
import silkenco.actors.WolfPack;

public class WolfDenTest {

    private World world;
    private WolfPack pack;

    @BeforeEach
    public void setup(){
        world = new World(5);
        pack = new WolfPack();
    }

    @Test
    public void foreignWolfCannotEnterDen(){
        WolfPack foreignPack = new WolfPack();
        AdultWolf foreignWolf = new AdultWolf(foreignPack, false);

        Location location = new Location(2, 2);

        //lav hule til flok
        WolfDen den = new WolfDen(pack);
        den.makeDen(location, world);
        pack.setHome(den);

        //sæt femmed ulv ved hule
        world.setTile(location, foreignWolf);
        world.setCurrentLocation(location);

        //få ulv til at gå i hule
        den.enterDen(foreignWolf, world);

        //tjek at ulv ikke gik ind
        assertFalse(den.getWolves().contains(foreignWolf));

        //er hule tom stadig
        assertTrue(den.getWolves().isEmpty());

        //er fremmed ulv der stadig i world
        assertTrue(world.isOnTile(foreignWolf));
    }
}
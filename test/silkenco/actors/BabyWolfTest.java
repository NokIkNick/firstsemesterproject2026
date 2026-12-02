package silkenco.actors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import itumulator.world.Location;
import itumulator.world.World;

public class BabyWolfTest {

    private World world;
    private WolfPack pack;

    @BeforeEach
    public void setup(){
        world = new World(5);
        pack = new WolfPack();
    }

    @Test
    public void babyWolfJoinsPack(){
        BabyWolf baby = new BabyWolf(pack, false);

        //er baby medlem
        assertTrue(pack.getMembers().contains(baby));

        //er babu IKKE alfa
        assertNull(pack.getAlpha());
    }

@Test
public void babyWolfGrowsIntoAdult(){
    AdultWolf alpha = new AdultWolf(pack, false);
    BabyWolf baby = new BabyWolf(pack, false);

    world.setTile(new Location(0, 0), alpha);
    world.setTile(new Location(2, 2), baby);
    world.setCurrentLocation(world.getLocation(baby));
    baby.setAge(9);

    baby.act(world);

    //er ulvebabe fjernet fra verden
    assertFalse(world.contains(baby));

    //fjernet fra flokken
    assertFalse(pack.getMembers().contains(baby));

    //har flokken stadig to medlemmer
    assertEquals(2, pack.getMembers().size());

    //er nyt medlem voksen
    assertTrue(pack.getMembers().get(1) instanceof AdultWolf);
}
@Test
public void babyWolfBecomesAlphaWhenNoAdults(){
    BabyWolf baby = new BabyWolf(pack, false);
    world.setTile(new Location(2, 2), baby);
    world.setCurrentLocation(world.getLocation(baby));

    //flok er uden alfa
    assertNull(pack.getAlpha());
    baby.act(world);

    //flok er med alfa
    assertNotNull(pack.getAlpha());

    //alfa er voksen
    assertTrue(pack.getAlpha() instanceof AdultWolf);

    //baby væk?
    assertFalse(pack.getMembers().contains(baby));

    //flok bør stadig kun have et medlem
    assertEquals(1, pack.getMembers().size());
}
}
package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class WolfPackTest {
    WolfPack pack;

    @BeforeEach
    public void setup(){
        pack = new WolfPack();
    }

    @Test
    public void wolvesAreAddedToPack(){
        AdultWolf wolf = new AdultWolf(pack, false);
        AdultWolf wolf2 = new AdultWolf(pack, false);

        assertTrue(pack.getMembers().contains(wolf));
        assertTrue(pack.getMembers().contains(wolf2));
        assertTrue(pack.getMembers().size() == 2);
    }

    @Test
    public void adultWolfBecomesAlpha(){
        AdultWolf wolf = new AdultWolf(pack, false);
        AdultWolf wolf2 = new AdultWolf(pack, false);

        assertTrue(pack.getAlpha() == wolf);
    }

    @Test
    public void wolfIsRemovedFromPack(){
        AdultWolf wolf = new AdultWolf(pack, false);
        AdultWolf wolf2 = new AdultWolf(pack, false);

        pack.removeWolf(wolf2);

        assertTrue(!pack.getMembers().contains(wolf2));
        assertTrue(pack.getAlpha() == wolf);
    }

    @Test
    public void packChoosesNewAlpha(){
        AdultWolf wolf = new AdultWolf(pack, false);
        AdultWolf wolf2 = new AdultWolf(pack, false);

        pack.removeWolf(wolf);

        assertTrue(!pack.getMembers().contains(wolf));
        assertTrue(pack.getAlpha() == wolf2);
    }

    @Test
    public void emptyPackHasNoAlpha(){
        AdultWolf wolf = new AdultWolf(pack, false);

        pack.removeWolf(wolf);

        assertTrue(pack.getMembers().isEmpty());
        assertTrue(pack.getAlpha() == null);
    }
}
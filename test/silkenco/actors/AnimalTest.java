package silkenco.actors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.enums.AnimalState;

public class AnimalTest {
    World world;
    TestAnimal animal;

    //Animal er abstrakt, så vi laver et simpelt dyr der kun bruger det Animal selv gør.
    private static class TestAnimal extends Animal {
        public TestAnimal(){
            super(100, 100, 50, 0, 100, false);
        }

        @Override
        protected Class<? extends Animal> getSpecies(){
            return TestAnimal.class;
        }

        @Override
        protected void move(World world){
        }

        @Override
        protected void die(World world){
            this.isAlive = false;
            world.delete(this);
        }
    }

    @BeforeEach
    public void setup(){
        world = new World(5);
        animal = new TestAnimal();
        world.setTile(new Location(2, 2), animal);
    }

    @Test
    public void animalStartsAliveAndRoaming(){
        assertTrue(animal.isAlive());
        assertEquals(AnimalState.ROAMING, animal.getCurrentState());
        assertEquals(0, animal.getAge());
        assertEquals(100, animal.getHunger());
    }

    @Test
    public void animalAges(){
        animal.act(world);
        animal.act(world);

        assertEquals(2, animal.getAge());
        assertTrue(world.contains(animal));
    }

    @Test
    public void animalDiesOfHunger(){
        animal.setHunger(0);
        animal.act(world);

        assertFalse(world.contains(animal));
        assertFalse(animal.isAlive());
    }

    @Test
    public void animalDiesOfOldAge(){
        //Præcis max alder er stadig ok.
        animal.setAge(animal.getMaxAge());
        animal.act(world);
        assertTrue(world.contains(animal));

        //Nu er den over.
        animal.act(world);
        assertFalse(world.contains(animal));
    }

    @Test
    public void animalDiesWithoutHealth(){
        animal.health = 0;
        animal.act(world);

        assertFalse(world.contains(animal));
    }

    @Test
    public void deadAnimalDoesNotAge(){
        animal.setHunger(0);
        animal.act(world);

        //Den døde før den nåede at blive ældre.
        assertEquals(0, animal.getAge());
    }

    @Test
    public void setMaxAge(){
        animal.setMaxAge(5);

        assertEquals(5, animal.getMaxAge());
    }

    @Test
    public void useEnergy(){
        animal.useEnergy();

        assertEquals(90, animal.currentEnergy);
    }

    @Test
    public void useEnergyWithNoEnergyThrows(){
        animal.currentEnergy = 0;

        assertThrows(RuntimeException.class, () -> animal.useEnergy());
    }

    @Test
    public void maxEnergyIsFullInPrime(){
        animal.setAge(25); //half of maxAge 50

        assertEquals(100, animal.getMaxEnergy());
    }

    @Test
    public void maxEnergyDeclinesWithAge(){
        animal.setAge(38);
        int middleAged = animal.getMaxEnergy();
        animal.setAge(50);
        int old = animal.getMaxEnergy();

        assertTrue(middleAged < 100);
        assertTrue(old < middleAged);
        assertEquals(50, old);
    }

    @Test
    public void sleepOnlyRestoresAgeAdjustedMaxEnergy(){
        animal.setAge(50);
        animal.currentEnergy = 10;
        animal.sleep();

        assertEquals(50, animal.currentEnergy);
    }

    @Test
    public void sleepGivesEnergyBack(){
        animal.currentEnergy = 10;
        animal.sleep();

        assertEquals(animal.getMaxEnergy(), animal.currentEnergy);
    }

    @Test
    public void moveTowardsDiagonally(){
        animal.moveTowards(new Location(4, 0), world);

        assertEquals(new Location(3, 1), world.getLocation(animal));
    }

    @Test
    public void moveTowardsOnlyX(){
        animal.moveTowards(new Location(0, 2), world);

        assertEquals(new Location(1, 2), world.getLocation(animal));
    }

    @Test
    public void moveTowardsOnlyY(){
        animal.moveTowards(new Location(2, 4), world);

        assertEquals(new Location(2, 3), world.getLocation(animal));
    }

    @Test
    public void moveTowardsWhenAlreadyThere(){
        animal.moveTowards(new Location(2, 2), world);

        //Står bare stille.
        assertEquals(new Location(2, 2), world.getLocation(animal));
    }

    @Test
    public void moveTowardsBlockedTile(){
        //Der står noget i vejen.
        world.setTile(new Location(3, 3), new TestAnimal());

        animal.moveTowards(new Location(4, 4), world);

        assertEquals(new Location(2, 2), world.getLocation(animal));
    }

    @Test
    public void animalGetsCordyceps(){
        assertFalse(animal.isInfected);
        animal.setInfected(true);
        assertTrue(animal.isInfected);
    }

    @Test
    public void animalSpreadsCordyceps(){
        animal.setInfected(true);
        TestAnimal animal2 = new TestAnimal();
        world.setTile(new Location(0,0), animal2);
        assertFalse(animal2.isInfected);
        animal.spreadSpores(world);
        assertTrue(animal2.isInfected);
    }
}

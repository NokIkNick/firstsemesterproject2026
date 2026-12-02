package silkenco.actors;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.enums.AnimalState;

public abstract class Bear extends Animal{

    protected Random random = new Random();
    private Territory territory;

    //max age measured in in-game days
    private static final int MAX_AGE_DAYS = 20;

    public Bear(int age, boolean isInfected){
        super(100, 100, MAX_AGE_DAYS * World.getTotalDayDuration(), age, 100, isInfected);
    }

    public void setTerritory(Territory territory) {
        this.territory = territory;
    }

    public Territory getTerritory() {
        return territory;
    }

    /**
     * How strong the bear is in a fight. A well fed, rested and healthy bear is stronger.
     * @return the sum of hunger, current energy and health.
     */
    public double getFightingStrength(){
        return this.hunger + this.currentEnergy + this.health;
    }

    @Override
    protected void actNormal(World world){
        //aging, infection toll and dying from hunger/age/health are handled in Animal
        super.actNormal(world);

        //the bear may have died in super.actNormal(); a dead bear must not keep acting.
        if(!this.isAlive){
            return;
        }

        this.hunger--;

        if(world.isNight() && currentState != AnimalState.SLEEPING){
            prevState = currentState;
            currentState = AnimalState.SLEEPING;
        }

        if(world.isDay() && currentState == AnimalState.SLEEPING){
            currentState = prevState;
            prevState = currentState;
        }

        if(currentState == AnimalState.SLEEPING){
            this.sleep();
            return;
        }

        //only reached if the bear is alive and awake
        this.behave(world);
    }

    /**
     * What the bear does on a normal step. Subclasses override this instead of act(),
     * so the upkeep in act() (aging, hunger, dying, sleeping) always runs first. This was a pattern I thought we could use.
     * @param world
     */
    protected void behave(World world){
        this.move(world);
    }

    @Override
    public void move(World world){
        List<Location> territoryTiles = new ArrayList<>(this.territory.getTerritoryLocations());
        List<Location> surroundingLocations = new ArrayList<>(world.getEmptySurroundingTiles(world.getLocation(this)));
        List<Location> movableTiles = new ArrayList<>();

        //creating union.
        for (Location location : surroundingLocations) {
            if(territoryTiles.contains(location)){
                movableTiles.add(location);
            }
        }

        //No free tiles to move to.
        if(movableTiles.isEmpty()) return;

        world.move(this, movableTiles.get(random.nextInt(movableTiles.size())));
        
    }

    @Override 
    public abstract void die(World world);

    @Override
    protected Class<? extends Animal> getSpecies() {
        return Bear.class;
    }
}

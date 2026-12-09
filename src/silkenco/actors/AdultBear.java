package silkenco.actors;

import java.awt.Color;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.World;
import silkenco.enums.AnimalState;
import silkenco.util.Locator;

public class AdultBear extends Bear implements IBreedable<AdultBear>, DynamicDisplayInformationProvider{
    
    private List<Class<? extends Animal>> huntingTargets = List.of(Rabbit.class, Wolf.class);
    private Animal currentTarget = null;
    private BerryBush currentBush = null;
    private static final int HUNGER_THRESHOLD = 20;
    private static final int MAX_HUNGER = 100;
    //how much room the bear needs in its stomach before it goes for berries
    private static final int BERRY_HUNGER_ROOM = 10;

    public AdultBear(boolean isInfected){
        super(1, isInfected);
    }

    /**
     * Locates the closest {@link Animal} of a Set of {@link Animal} and sets the field currentTarget to the found {@link Animal}.
     * @param prey Set of {@link Animal} to look through.
     * @param world
     */
    public void locateTarget(Set<Animal> prey, World world){
        this.currentTarget = Locator.locateClosestFromCollection(world, world.getLocation(this), prey);
        
        if(currentTarget == null) return;

        super.setCurrentState(AnimalState.HUNTING);
    }

    /**
     * Iterates over every tile in the bears territory, and looks for the hunting targets specified in the huntingTargets field on AdultBear.
     * @param world
     * @return Set of {@link Animal} found inside the territory.
     */
    public Set<Animal> scanTerritoryForNewTarget(World world){
        return super.getTerritory().scanTerritory(world, this.huntingTargets);
    }

    /**
     * Searches the whole world for prey.
     * Finds the closest animal of each hunting target type, and then hunts the closest of those.
     * @param world
     * @return true if a target was found, false if there is no prey anywhere.
     */
    public boolean searchOutsideTerritory(World world){
        Location here = world.getLocation(this);
        Set<Animal> candidates = new HashSet<>();
        for (Class<? extends Animal> preyClass : this.huntingTargets) {
            Animal closest = Locator.locateClosest(world, here, preyClass);
            if(closest != null){
                candidates.add(closest);
            }
        }

        if(candidates.isEmpty()) return false;

        locateTarget(candidates, world);
        return true;
    }

    /**
     * Finds the closest bush with ripe berries inside the territory.
     * @param world
     * @return the closest ripe bush, or null if there are none.
     */
    public BerryBush locateBerriesInTerritory(World world){
        Set<BerryBush> ripeBushes = new HashSet<>();
        for (BerryBush bush : super.getTerritory().getAllInTerritory(world, BerryBush.class)) {
            if(bush.hasBerries()){
                ripeBushes.add(bush);
            }
        }
        return Locator.locateClosestFromCollection(world, world.getLocation(this), ripeBushes);
    }

    /**
     * The bear only bothers with berries if it has room for them, so they aren't wasted.
     */
    private boolean wantsBerries(){
        return this.hunger <= MAX_HUNGER - BERRY_HUNGER_ROOM;
    }

    /**
     * Picks what to do while roaming, in order of priority:
     * 1. Prey in the territory -> hunt it.
     * 2. Ripe berries in the territory -> forage them.
     * 3. No berries in the territory and very hungry -> hunt outside the territory.
     * @param world
     * @return true if the bear found something to do.
     */
    private boolean chooseFoodSource(World world){
        Set<Animal> found = scanTerritoryForNewTarget(world);
        if(!found.isEmpty()){
            this.currentBush = null;
            locateTarget(found, world);
            return true;
        }

        BerryBush bush = locateBerriesInTerritory(world);
        if(bush != null){
            if(!wantsBerries()) return false;
            this.currentBush = bush;
            super.setCurrentState(AnimalState.FORAGING);
            return true;
        }

        //Only leaves the territory when there are no berries left at home
        return hunger <= HUNGER_THRESHOLD && searchOutsideTerritory(world);
    }

    /**
     * Finds the closest other bear standing inside this bear's territory.
     * @param world
     * @return the closest intruding bear, or null if there are none.
     */
    private Bear findIntruder(World world){
        Set<Bear> intruders = new HashSet<>();
        for (Bear bear : super.getTerritory().getAllInTerritory(world, Bear.class)) {
            if(bear != this){
                intruders.add(bear);
            }
        }
        return Locator.locateClosestFromCollection(world, world.getLocation(this), intruders);
    }

    /**
     * Chases any bear that enters the territory and fights it once they are next to each other.
     * Defending the territory takes priority over food.
     * @param world
     * @return true if the bear spent its turn defending (or died doing so).
     */
    private boolean defendTerritory(World world){
        Bear intruder = findIntruder(world);

        if(intruder == null){
            //The intruder left or is dead, go back to normal life
            if(super.getCurrentState() == AnimalState.DEFENDING){
                stopDefending(world);
            }
            return false;
        }

        this.currentTarget = null;
        this.currentBush = null;
        super.setCurrentState(AnimalState.DEFENDING);

        Location intruderLocation = world.getLocation(intruder);
        if(!world.getSurroundingTiles(world.getLocation(this), 1).contains(intruderLocation)){
            moveTowards(intruderLocation, world);
        }
        if(world.getSurroundingTiles(world.getLocation(this), 1).contains(intruderLocation)){
            fight(world, intruder);
        }
        return true;
    }

    /**
     * Fights another bear to the death.
     * If the two territories overlap, both bears have a right to be there, so the winner is random.
     * Otherwise the strongest bear wins (hunger + energy + health), and on a tie the owner of the territory (this bear) wins.
     * @param world
     * @param intruder the bear that entered this bear's territory.
     */
    private void fight(World world, Bear intruder){
        Bear winner;
        if(super.getTerritory().intersects(intruder.getTerritory())){
            winner = random.nextBoolean() ? this : intruder;
        }else if(intruder.getFightingStrength() > this.getFightingStrength()){
            winner = intruder;
        }else{
            winner = this;
        }

        if(winner == this){
            intruder.die(world);
            stopDefending(world);
        }else{
            this.die(world);
        }
    }

    private void stopDefending(World world){
        if(super.getTerritory().isInTerritory(world, this)){
            super.setCurrentState(AnimalState.ROAMING);
        }else{
            super.setCurrentState(AnimalState.HOMEBOUND);
        }
    }

    @Override
    protected void behave(World world){

        //DEFENDING THE TERRITORY AGAINST OTHER BEARS
        if(defendTerritory(world)) return;

        //IF FREE ROAMING IN TERRITORY
        if(super.getCurrentState() == AnimalState.ROAMING){
            chooseFoodSource(world);
        }

        //FORAGING STATE
        if(super.getCurrentState() == AnimalState.FORAGING){
            //Prey in the territory always takes priority over berries
            Set<Animal> found = scanTerritoryForNewTarget(world);
            if(!found.isEmpty()){
                this.currentBush = null;
                locateTarget(found, world);
            }else{
                boolean bushValid = currentBush != null && world.contains(currentBush) && currentBush.hasBerries();

                if(bushValid){
                    Location bushLocation = world.getLocation(this.currentBush);
                    if(!world.getSurroundingTiles(world.getLocation(this), 1).contains(bushLocation)){
                        moveTowards(bushLocation, world);
                    }
                    if(world.getSurroundingTiles(world.getLocation(this), 1).contains(bushLocation)){
                        this.hunger = Math.min(MAX_HUNGER, this.hunger + this.currentBush.eat());
                        this.currentBush = null;
                        super.setCurrentState(AnimalState.ROAMING);
                    }
                    return;
                }

                //Bush got eaten or removed, look for something else
                this.currentBush = null;
                super.setCurrentState(AnimalState.ROAMING);
                if(!chooseFoodSource(world)){
                    this.move(world);
                    return;
                }
            }
        }

        //HUNTING STATE
        if(super.getCurrentState() == AnimalState.HUNTING){
            //isOnTile throws if the target was deleted, so check contains first
            boolean targetValid = currentTarget != null  && world.contains(currentTarget) && world.isOnTile(currentTarget) && currentTarget.isAlive();

            if(targetValid){
                moveTowards(world.getLocation(this.currentTarget), world);
                if(world.getSurroundingTiles(world.getLocation(this), 1).contains(world.getLocation(this.currentTarget))){
                    this.currentTarget.die(world);
                    this.hunger = 100;
                }
                return;
            }

            //Target got away or died
            this.currentTarget = null;
            headTowardsHome(world);
            return;
        }

        //ON ITS WAY HOME
        if(super.getCurrentState() == AnimalState.HOMEBOUND){
            if(super.getTerritory().isInTerritory(world, this)){
                this.currentState = AnimalState.ROAMING;
            }else {
                headTowardsHome(world);
                return;
            }
        }

        //nothing else to do, so wander around the territory
        this.move(world);
    }

    private void headTowardsHome(World world){
        if(this.currentState != AnimalState.HOMEBOUND){
            this.prevState = this.currentState;
            this.currentState = AnimalState.HOMEBOUND;
        }
        
        super.moveTowards(super.getTerritory().getCenter(), world);
    }

    @Override
    public AdultBear detectMate(World world) {
        throw new UnsupportedOperationException("Unimplemented method 'detectMate'");
    }

    @Override
    public void reproduce(World world, AdultBear chosenMate) {
        throw new UnsupportedOperationException("Unimplemented method 'reproduce'");
    }

    @Override
    public void die(World world) {
        //infected bears never leave a carcass
        if (currentState == AnimalState.ROAMING && !this.getIsInfected()){
            Location currentLoc = world.getLocation(this);
            this.isAlive = false;
            world.delete(this);
            world.setTile(currentLoc, new Carcass(60, false));
        }
        else{
            this.isAlive = false;
            world.delete(this);
        }
    }

    @Override
    public DisplayInformation getInformation() {
        if(this.isInfected){
            if(currentState == AnimalState.SLEEPING){
                return new DisplayInformation(Color.PINK, "bear-fungi-sleeping");
            }
            return new DisplayInformation(Color.PINK, "bear-fungi");
        }else {
            if(currentState == AnimalState.SLEEPING){
                return new DisplayInformation(Color.PINK, "bear-sleeping");
            }
            return new DisplayInformation(Color.PINK, "bear");
        }
    }

}

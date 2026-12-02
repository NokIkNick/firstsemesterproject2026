package silkenco.actors;

import java.util.List;
import java.util.Random;
import java.util.Set;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;
import silkenco.util.Locator;
import silkenco.enums.AnimalState;

public abstract class Animal implements Actor{
    
    protected int hunger;
    protected int age;
    //max energy in the animal's prime; the effective max shrinks with age, see getMaxEnergy()
    protected int maxEnergy;
    protected int currentEnergy;
    protected int maxAge;
    protected double health;
    protected AnimalState currentState;
    protected AnimalState prevState;
    protected boolean isAlive;
    protected boolean isInfected;
    protected final double INFECTION_TOLL = 0.1;
    protected static final double ENERGY_DECLINE_START = 0.5;
    protected static final double MIN_ENERGY_FRACTION = 0.5;
    private Random random = new Random();
    

    public Animal(int hunger, int energy, int maxAge, int age, int health, boolean isInfected){
        this.hunger = hunger;
        this.age = age;
        this.maxEnergy = energy;
        this.maxAge = maxAge;
        this.currentEnergy = getMaxEnergy();
        this.health = health; 
        this.currentState = AnimalState.ROAMING;
        this.prevState = this.currentState;
        this.isAlive = true;
        this.isInfected = isInfected;
    }

    public void moveTowards(Location location, World world){ 
        int LocationX = location.getX();
        int LocationY = location.getY();
        int thisLocationX = world.getLocation(this).getX();
        int thisLocationY = world.getLocation(this).getY();
        Location newloc;
        if (!(LocationX - thisLocationX == 0) && !(LocationY - thisLocationY == 0)){
            //move diagonally
            newloc = new Location(thisLocationX + Locator.toNearestOne(LocationX - thisLocationX),thisLocationY + Locator.toNearestOne(LocationY - thisLocationY));
            
        }
        else if(!(LocationX - thisLocationX == 0)){
                //move towards X
                newloc = new Location(thisLocationX + Locator.toNearestOne(LocationX - thisLocationX),thisLocationY);
                

        }
        else if(!(LocationY - thisLocationY == 0)){
                //Move towards Y
                newloc = new Location(thisLocationX,thisLocationY + Locator.toNearestOne(LocationY - thisLocationY));
                
        }
        else{
            //Already at target!!!
            newloc = world.getLocation(this);
        }
        if (world.isTileEmpty(newloc)){
            world.move(this, newloc);
        }
        
    }

    protected void sleep(){
        currentEnergy = getMaxEnergy();
    }

    /**
     * The max energy the animal can have at its current age. It stays at maxEnergy until
     * ENERGY_DECLINE_START of its life has passed, then declines linearly to
     * MIN_ENERGY_FRACTION * maxEnergy when it reaches maxAge.
     */
    public int getMaxEnergy(){
        if(maxAge <= 0) return maxEnergy;
        double lifeFraction = Math.min(1.0, (double) age / maxAge);
        if(lifeFraction <= ENERGY_DECLINE_START) return maxEnergy;

        double declineProgress = (lifeFraction - ENERGY_DECLINE_START) / (1.0 - ENERGY_DECLINE_START);
        double fraction = 1.0 - declineProgress * (1.0 - MIN_ENERGY_FRACTION);
        return (int) Math.round(maxEnergy * fraction);
    }

    /**
     * Entry point called by the simulator. Final so no subclass can bypass the infection check:
     * an infected animal that is on the map runs actInfected() instead of its normal behaviour.
     * Subclasses put their normal behaviour in actNormal().
     * An infected animal that is off the map (e.g. inside a burrow or den) keeps its normal
     * behaviour, so it can still leave and start seeking its own kind.
     */
    @Override
    public final void act(World world){
        if(isInfected && world.isOnTile(this)){
            actInfected(world);
        }else{
            actNormal(world);
        }
    }

    /**
     * Normal (healthy) behaviour. Subclasses override this and call super.actNormal(world) first,
     * then check world.contains(this) in case the animal died.
     */
    protected void actNormal(World world){
        upkeep(world);
    }

    /**
     * Behaviour shared by every infected animal: ignore everything else and
     * seek out its own species, staying close so spores spread when it dies.
     */
    protected void actInfected(World world){
        if(!upkeep(world)) return;

        //infected animals are always out roaming, so they die in the open (and leave a carcass)
        currentState = AnimalState.ROAMING;

        Animal closest = findClosestNonInfectedOfSpecies(world);
        if(closest == null){
            move(world);
            return;
        }

        Location closestLocation = world.getLocation(closest);
        //already next to one of its kind, so stay put
        if(world.getSurroundingTiles(world.getLocation(this)).contains(closestLocation)){
            return;
        }
        moveTowards(closestLocation, world);
    }

    /**
     * Aging, infection toll and dying. Shared by both healthy and infected behaviour.
     * @return true if the animal is still alive afterwards.
     */
    protected boolean upkeep(World world){
        if(this.hunger <= 0 || this.age > this.maxAge || this.health <= 0){

            if(isInfected && random.nextInt(0,2) == 1){
                spreadSpores(world);
            }

            this.die(world);
            return false;
        }

        if(isInfected){
            //toll grows with age measured in in-game days (fractional), not ticks
            double ageInDays = (double) this.age / World.getTotalDayDuration();
            this.health -= ageInDays * INFECTION_TOLL;
        }

        this.age++;
        //an older animal can't hold as much energy as it used to
        this.currentEnergy = Math.min(this.currentEnergy, getMaxEnergy());
        return true;
    }

    /**
     * Finds the closest other animal of the same species that is on the map.
     * @return the closest one, or null if there are none.
     */
    protected Animal findClosestNonInfectedOfSpecies(World world){
        Location here = world.getLocation(this);
        //surrounding tiles never include our own tile, so we never find ourselves
        Set<Location> tiles = world.getSurroundingTiles(here, world.getSize());
        Set<? extends Animal> sameSpecies = world.getAll(getSpecies(), tiles);

        //This is a java stream, if you're reading this, and you don't know what that is, look it up in the docs :)
        List<? extends Animal> nonInfected = sameSpecies.stream().filter(a -> !a.getIsInfected()).toList();
        return Locator.locateClosestFromCollection(world, here, nonInfected);
    }

    protected void spreadSpores(World world){
        //an animal dying inside a burrow/den has no location, so there is nobody to spread to
        if(!world.isOnTile(this)) return;

        Set<Location> tiles = world.getSurroundingTiles(world.getLocation(this), 2);
        Set<? extends Animal> found = world.getAll(getSpecies(), tiles);

        for (Animal animal : found) {
            if(!animal.getIsInfected()){
                animal.setInfected(true);
            }
        }
    }

    public void useEnergy(){
        if (currentEnergy <= 0) {
            throw new RuntimeException("Could not reduce energy, due to energy being too low."); //TODO make proper exception
        }
        currentEnergy = currentEnergy - 10;

    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(int maxAge) {
        this.maxAge = maxAge;
    }

    public void setHunger(int hunger) {
        this.hunger = hunger;
    }

    public int getHunger() {
        return hunger;
    }

    public void setCurrentState(AnimalState currentState) {
        this.currentState = currentState;
    }

    public AnimalState getCurrentState() {
        return currentState;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public void setInfected(boolean isInfected) {
        this.isInfected = isInfected;
    }

    public boolean getIsInfected(){
        return this.isInfected;
    }


    /**
     * Returns the species base class of this animal (e.g. Rabbit.class for both
     * AdultRabbit and BabyRabbit), so species-wide lookups match every life stage.
     */
    protected abstract Class<? extends Animal> getSpecies();
    protected abstract void move(World world);
    protected abstract void die(World world);
    
}

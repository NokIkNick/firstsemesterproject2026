package silkenco.actors;
import itumulator.world.Location;
import itumulator.world.World;
import silkenco.nonblocking.WolfDen;
import silkenco.util.Locator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import silkenco.enums.AnimalState;


public abstract class Wolf extends Animal{
    protected Random random = new Random();
    protected WolfPack pack;
    //hvor meget sover ulven
    private static final int SLEEP_DURATION = 7;
    //resterende steps af ulvesøvn
    private int sleepTimer = 0;
    //har ulv sovet i nat
    private boolean hasSleptTonight = false;
    //step siden nat startede
    private int nightSteps = 0; 
    
    //Husk at have pack i konstruktør i baby og voksen
    public Wolf(int age, WolfPack pack, boolean isInfected){
        super(100, 100, 60, age, 100, isInfected);
        currentState = AnimalState.ROAMING; 
        this.pack = pack;
        pack.addWolf(this);
    }

@Override
protected void actNormal(World world){
    super.actNormal(world);
    // Er ulv i live?
    if(!world.contains(this)) return;
    hunger -= 2;
    //resetter nattesøvn
    if(world.isDay()){
        hasSleptTonight = false;
        nightSteps = 0;
    }else{
        nightSteps++;
    }
    //in case ulv allerede sover
    if(currentState == AnimalState.SLEEPING){
        this.sleep();
        sleepTimer--;
        //ulv vågner efter timer
        if(sleepTimer <= 0){
            currentState = prevState;
        }
        return;
    }

    //ulv sover om natten eller når træt
    if((world.isNight() && !hasSleptTonight && nightSteps >= 3 && hunger > 40)
        || currentEnergy < 10){

        //gem state inden søvn
        prevState = currentState;
        currentState = AnimalState.SLEEPING;
        sleepTimer = SLEEP_DURATION;

        //registrer ulv har påbegyndt søvn
        if(world.isNight()){
            hasSleptTonight = true;
        }
        return;
    }
    this.behave(world);
}
protected void behave(World world){
    //dealer med ulvene i hulen
    if(currentState == AnimalState.HOME){
        //går ud af hule hvis sulten eller not horny
        if(hunger <= 40 || !shouldGoHome()){
            leaveHome(world);
        }
        return;
    }
    //jag, hvis flok har et bytte eller sulten
    if(pack.getTarget() != null || hunger <= 80){
        hunt(world);
    //går hjem hvis in the mood;)
    }else if(shouldGoHome()){
        // går til hule hvis dne ikke står på den
        if(!isOnEntrance(world)){
            goTowardsHome(world);
        }
        //gå indenfor
        if(isOnEntrance(world)){
            enterHome(world);
        }
    }else{
        followPack(world);
    }
    if(currentEnergy >= 10){
        this.useEnergy();
    }
}
@Override
protected void move(World world) {
    Set<Location> emptyTiles = world.getEmptySurroundingTiles();
    if (emptyTiles.isEmpty()) {
        return;
    }
    List<Location> tiles = new ArrayList<>(emptyTiles);
    Location nextLocation = tiles.get(random.nextInt(tiles.size()));
    world.move(this, nextLocation);
}

    public void hunt(World world){
        Location origin = world.getLocation(this);
        Carcass carcass = Locator.locateClosest(world, origin, Carcass.class);
        if(carcass != null){
            Location carcassLocation = world.getLocation(carcass);
        int xdiff = Math.abs(origin.getX() - carcassLocation.getX());
        int ydiff = Math.abs(origin.getY() - carcassLocation.getY());
        if (xdiff <= 1 && ydiff <= 1) {
            eat(carcass, world);
            } else {
            this.moveTowards(carcassLocation, world);
        }
        return; 
        }
        Rabbit target = pack.getTarget();
        //mangler flokken et bytte?
        if(target == null || !world.contains(target)||!world.isOnTile(target)){
            //finder ny kanin som floks bytte
            target = Locator.locateClosest(world, origin, Rabbit.class);
            pack.chooseTarget(target);
        }
        //hvis der stadig mangler et bytte så move
        if(target == null || !world.contains(target)||!world.isOnTile(target)){
            pack.chooseTarget(null);
            this.move(world);
            return;
        }
        //finder location på bytte
        Location targetLocation = world.getLocation(target);

        int xdiff = Math.abs(origin.getX() - targetLocation.getX());
        int ydiff = Math.abs(origin.getY() - targetLocation.getY());

        if (xdiff <= 1 && ydiff <= 1) {
            target.die(world);
            pack.chooseTarget(null);
        } else {
            this.moveTowards(targetLocation, world);
        }
}

    private void eat(Carcass carcass, World world) {
        for(Wolf wolf : pack.getMembers()){
            //er ulv udenfor hulen og vågen
            if(world.contains(wolf) && world.isOnTile(wolf) && wolf.currentState != AnimalState.SLEEPING){
                //deltager ulv i jagt
                if(wolf.hunger<= 80 || pack.getTarget() != null){
                    wolf.hunger = 100; 
                    wolf.currentEnergy = wolf.getMaxEnergy();
                }
            }
        }
        carcass.getEaten(world);
        pack.chooseTarget(null);
    }
    public void followPack(World world) {
        Wolf alpha = pack.getAlpha(); 
       //hvis alfa ikke er der, chiller de
        if(alpha == null || !world.contains(alpha)||!world.isOnTile(alpha)){
            this.move(world);
            return; 
        }
        //alfa leder flok ved at gå rundt
        if(alpha == this){
            this.move(world);
        }
    Location alphaLocation = world.getLocation(alpha); 
    Location origin = world.getLocation(this);
    int xdiff = Math.abs(origin.getX() - alphaLocation.getX());
    int ydiff = Math.abs(origin.getY() - alphaLocation.getY());
    if (xdiff > 1 || ydiff > 1) {
        this.moveTowards(alphaLocation, world);
    }else{
        this.move(world);
    }

}
@Override
public void moveTowards(Location location, World world){
Location origin = world.getLocation(this);
//forsøg alm moveTowards
super.moveTowards(location, world);
//Har ulv ikke flyttet sig (nok fordi noget er i vejen)
if(origin.equals(world.getLocation(this)) && !origin.equals(location)){
    //lav random bevægelse
    this.move(world);
}
} 
protected void goTowardsHome(World world){
    //har ulven/flokken en hule-check
    if(pack.getHome() == null){
        return; 
    }
    //hvor hule?
    Location homeLocation = pack.getHome().getLocation();
    this.moveTowards(homeLocation,world);
}

@Override
protected void die(World world){
    //gem placering
    Location currentLoc = null;
    if(world.isOnTile(this)){
        currentLoc = world.getLocation(this);
    }
    this.isAlive = false;
    //fjern fra hulemedlemmer
    if(pack.getHome() != null){
        pack.getHome().removeFromDen(this);
    }
    pack.removeWolf(this);
    world.delete(this);
    //dør ulv udenfor hule laver den kadaver (inficerede ulve efterlader intet kadaver)
    if(currentLoc != null && !this.getIsInfected()){
        int size = 35;
        if(this instanceof BabyWolf){
            size = 25;
        }
        world.setTile(currentLoc, new Carcass(size, false));
    }
}

protected void enterHome(World world){
    if(pack.getHome() == null){
        return;
    }
    //gå ind
    pack.getHome().enterDen(this,world);

    //gik du ind? Så du hjemme...
    if(pack.getHome().getWolves().contains(this)){
        currentState = AnimalState.HOME;
    }

}

protected void leaveHome(World world){
    if(pack.getHome() == null){
        return;
    }

    if(currentState!=AnimalState.HOME){
        return;
    }
    //gå ud
    pack.getHome().leaveDen(this,world);

    if(!pack.getHome().getWolves().contains(this)){
        currentState = AnimalState.ROAMING;
    }
}

protected boolean isOnEntrance(World world){
    if(pack.getHome()==null){
        return false;
    }
    Location currentLocation = world.getLocation(this);
    //står ulv på hulen eller hvad
    return pack.getHome().getLocation().equals(currentLocation);
}

protected boolean shouldGoHome(){
    if(pack.getHome()==null){
        return false;
    }
    if(!(this instanceof AdultWolf)){
    return false;
    }
    AdultWolf adult = (AdultWolf) this;
    //in case mage ikke er klar 
    if(adult.getReproductionTimer() != 0||hunger<=80 ||currentEnergy < 10){
    return false;
    }    
    //vil nogen parre sig?
    for(Wolf wolf : pack.getMembers()){
        if(wolf != this && wolf instanceof AdultWolf){
            AdultWolf mate = (AdultWolf) wolf;
            if(mate.getReproductionTimer() == 0 && mate.hunger > 80 
            && mate.currentEnergy > 10 && mate.currentState != AnimalState.SLEEPING){
                return true;
            }
            }
        }
        //ingen partner at finde miv
        return false; 

    }

    @Override
    protected Class<? extends Animal> getSpecies() {
        return Wolf.class;
    }
}

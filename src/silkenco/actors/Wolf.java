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
    
    //Husk at have pack i konstruktør i baby og voksen
    public Wolf(int age, WolfPack pack, boolean isInfected){
        super(100, 100, 50, age, 100, isInfected);
        currentState = AnimalState.ROAMING; 
        this.pack = pack;
        pack.addWolf(this);
    }

    @Override
    protected void actNormal(World world){
        super.actNormal(world);

        //hvis ulv er død-check
        if(!world.contains(this)) return;

        //er ulv i hule
        if(currentState == AnimalState.HOME){

        // gå ud af hule hvis du er sulten eller har done the deed..
        if(hunger <= 40 || !shouldGoHome()){
            leaveHome(world);
        }

        // Ulven bliver også sulten inde i hulen
        hunger -= 4;
        return;
    }    
        
        //hvis ulven sover får den strøm men kan stadig blive meee sulten
        if(currentState == AnimalState.SLEEPING){
            this.sleep();
            //TODO sov 10 steps evt. om natten fordi kanin
            currentState = AnimalState.ROAMING;
            hunger -= 4;
            return;
        }
        //MEN hvis ulv er træt(for lidt energi til en hel act) sover den
        if(currentEnergy < 10){
            currentState = AnimalState.SLEEPING;
            hunger -= 4; 
            return;
        }
         

        //vælger mellem flokvibe eller jagt
        if(pack.getTarget() != null || hunger <= 40){
            hunt(world);
        // gå hjemad hvis in the mood
        }else if(shouldGoHome()){

        // gTH hvis ikke hjemme
        if(!isOnEntrance(world)){
            goTowardsHome(world);
        }

        // går ind
        if(isOnEntrance(world)){
            enterHome(world);
        }
    
        }else{
            followPack(world);
        }
        hunger-=4;
        
        //hviis den har energi, reduceres den yderligere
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
        Rabbit target = pack.getTarget();
        if(target == null){
            Rabbit rabbit = Locator.locateClosest(world, world.getLocation(this), Rabbit.class);
            
            if(rabbit!= null){
                pack.chooseTarget(rabbit);
            }

            return;
        }
        if (!world.contains(target)) {
            pack.chooseTarget(null);
            return;
        }

        // ser om kaninen stadig er i verden
        Location targetLocation = world.getLocation(target);

        if (targetLocation == null) {
            pack.chooseTarget(null);
            return;
        }

        Location origin = world.getLocation(this);

        int xdiff = Math.abs(origin.getX() - targetLocation.getX());
        int ydiff = Math.abs(origin.getY() - targetLocation.getY());

        if (xdiff <= 1 && ydiff <= 1) {
            eat(target, world);
        } else {
            this.moveTowards(targetLocation, world);
        }

}

    private void eat(Rabbit rabbit, World world) {
        rabbit.die(world);
        hunger = 100;
        currentEnergy = getMaxEnergy();
        pack.chooseTarget(null);
    }

    public void followPack(World world) {
        Wolf alpha = pack.getAlpha(); 
       
        if(alpha == null || !world.contains(alpha)){
            return; 
        }

        if(alpha == this){
            this.move(world);
        }

        Location alphaLocation = world.getLocation(alpha); 
        Location origin = world.getLocation(this);

        if(alphaLocation == null){
            return;
        }

    int xdiff = Math.abs(origin.getX() - alphaLocation.getX());
    int ydiff = Math.abs(origin.getY() - alphaLocation.getY());

    if (xdiff > 1 || ydiff > 1) {
        this.moveTowards(alphaLocation, world);
    }
    //TODO går ulvene evt. oveni hinanden?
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
protected void die(World world) {
    if(pack.getHome()!= null){
        pack.getHome().removeFromDen(this);
    }
    pack.removeWolf(this);
    if (currentState == AnimalState.ROAMING){
            Location currentLoc = world.getLocation(this);
            this.isAlive = false;
            world.delete(this);
            world.setTile(currentLoc, new Carcass(20, false));
        }
        else{
            this.isAlive = false;
            world.delete(this);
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
    //tager ikke højde for partners andre behov (sult, energi) pt.
    protected boolean shouldGoHome(){
        if(pack.getHome()==null){
            return false;
        }
        
        if(!(this instanceof AdultWolf)){
        return false;
        }

        AdultWolf adult = (AdultWolf) this;
        //er ulv klar 
        if(adult.getReproductionTimer() != 0){
        return false;
        }    
        //vil nogen parre sig?
        for(Wolf wolf : pack.getMembers()){

        if(wolf != this && wolf instanceof AdultWolf){

            AdultWolf mate = (AdultWolf) wolf;

            if(mate.getReproductionTimer() == 0){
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

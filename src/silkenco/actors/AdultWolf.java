package silkenco.actors;

import itumulator.executable.DisplayInformation;
import itumulator.world.Location;
import itumulator.world.World;
import silkenco.nonblocking.WolfDen;
import silkenco.enums.AnimalState;
import itumulator.executable.DynamicDisplayInformationProvider;


import java.awt.Color;
import java.util.*;

public class AdultWolf extends Wolf implements IBreedable<AdultWolf>, DynamicDisplayInformationProvider{
private int reproductionTimer;
private boolean isAlpha; 

    public AdultWolf(WolfPack pack, boolean isInfected){
        super(1, pack, isInfected);
        this.reproductionTimer = 0;
    }
@Override
protected void behave(World world){
    // nedtæller reproduktionstimeren når ulv er vågen
    if(this.reproductionTimer > 0){
        this.reproductionTimer--;
    }
    //slåskaaamp check
    if(world.isOnTile(this)){
    AdultWolf enemy = detectEnemy(world);
    // 10% sans for at slås hvis der er en fjende tæt på
    if(enemy != null && random.nextInt(10)==0){
        this.fight(enemy, world);
        return;
    }
}
    super.behave(world);

    //er jeg i live
    if(!world.contains(this)){
        return;
    }

    //ooga booga kun alfa må bygge hule
    if(pack.getAlpha() == this && pack.getHome() == null
        && world.isOnTile(this)){
        this.dig(world);
    }

    //er ulv in the mood
    if(reproductionTimer == 0 && currentState == AnimalState.HOME){

        AdultWolf chosenMate = detectMate(world);

        if(chosenMate != null){
            this.reproduce(world, chosenMate);
        }
    }
}

    private void dig(World world){
        Location location = world.getLocation(this);

        if(world.containsNonBlocking(location)){
            //CANT CREATE HOLE
            return;
        }
        //ny hule tilhører the PACK
        WolfDen den = new WolfDen(pack);
        
        den.makeDen(location, world);

        pack.setHome(den);

    }

@Override
public void reproduce(World world, AdultWolf chosenMate){
    if(pack.getHome() == null){
        return;
    }
    //dobbeltcheck om det er en passende partner
    if(chosenMate == null || chosenMate == this){
        return;
    }
    //er begge ulve i den samme hule
    if(!pack.getHome().getWolves().contains(this)
        || !pack.getHome().getWolves().contains(chosenMate)){
        return;
    }

    // dobbeltcheck samtykke
    if(this.reproductionTimer != 0
        || chosenMate.getReproductionTimer() != 0){
        return;
    }

    //find et sted baby kan blive født
    Set<Location> emptyLocationsSet =
        world.getEmptySurroundingTiles(pack.getHome().getLocation());

    //hvis der er crowded afbryder vi
    if(emptyLocationsSet.isEmpty()){
        return;
    }

    //putter ledige felter i en liste
    List<Location> emptyLocations = new ArrayList<>(emptyLocationsSet);

    //baby joiner flok
    BabyWolf baby = new BabyWolf(pack, this.isInfected);

    //baby placeres udenfor hule
    world.setTile(emptyLocations.get(
        random.nextInt(emptyLocations.size())), baby);

    //timer nulstilles
    chosenMate.resetReproductionTimer();
    this.resetReproductionTimer();
}


@Override
public AdultWolf detectMate(World world){
    if(pack.getHome() == null){
        return null;
    }

    if(!pack.getHome().getWolves().contains(this)){
        return null;
    }
    if(this.reproductionTimer != 0){
        return null;
    }

    //kigger på ulvene der også er i hule
    for(Wolf wolf : pack.getHome().getWolves()){
        //partner skal være en anden ulv og myndig
        if(wolf != this && wolf instanceof AdultWolf){

            AdultWolf mate = (AdultWolf) wolf;

            //giver partner samtykke
            if(mate.getReproductionTimer() == 0){
                return mate;
            }
        }
    }

    //hvis ingen andre ulve vil, returnerer den null://
    return null;
}

    public void setAlpha(boolean isAlpha){
        this.isAlpha = isAlpha; 
    }

    public boolean getIsAlpha(){
        return this.isAlpha;
    }

    public int getReproductionTimer(){
        return this.reproductionTimer;
    }

    public void resetReproductionTimer(){
        this.reproductionTimer = 15;
    }

    @Override
    public DisplayInformation getInformation() {
        if(isInfected){
            if(this.currentState == AnimalState.SLEEPING) return new DisplayInformation(Color.GREEN, "wolf-fungi-sleeping");
            return new DisplayInformation(Color.BLUE, "wolf-fungi");
        }
        if(this.currentState == AnimalState.SLEEPING) return new DisplayInformation(Color.GREEN, "wolf-sleeping");

        return new DisplayInformation(Color.BLUE, "wolf");
    }

protected AdultWolf detectEnemy(World world){
    // locater fliser omkring ulven
    Set<Location> surroundingTiles =
        world.getSurroundingTiles(world.getLocation(this), 1);

    // locater voksenulve på de omkringliggende fliser
    Set<AdultWolf> nearbyWolves =
        world.getAll(AdultWolf.class, surroundingTiles);

    // checker de omkringliggende ulve ud...
    for(AdultWolf wolf : nearbyWolves){

        // er ulven fra en anden flok?
        if(wolf != this && wolf.pack != this.pack){
            return wolf;
        }
    }

    // in case der ikke er fremmede ulve tæt på
    return null;
}
public double getFightingStrength(){
    return hunger + currentEnergy + health;
}

private void fight(AdultWolf enemy, World world){
    // udregner begge ulves kampstyrke
    double myStrength = this.getFightingStrength();
    double enemyStrength = enemy.getFightingStrength();

    // er denne ulv stærkest, dør modstanderen
    if(myStrength > enemyStrength){
        enemy.die(world);

    //er modstanderen stærkest, dør denne ulv
    }else if(myStrength < enemyStrength){
        this.die(world);

    // in case of samme kampstyrke vælges vinderen random
    }else{
        if(random.nextBoolean()){
            enemy.die(world);
        }else{
            this.die(world);
        }
    }
}
}


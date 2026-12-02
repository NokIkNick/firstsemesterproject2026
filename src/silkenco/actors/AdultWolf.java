package silkenco.actors;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.World;
import silkenco.nonblocking.WolfDen;
import silkenco.enums.AnimalState;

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
    protected void actNormal(World world){

        boolean asleep;

        if(currentState == AnimalState.SLEEPING){
            asleep = true;
        }else{
            asleep = false;
        }

        super.actNormal(world);
        //er ulv død?
        if(!world.contains(this)) 
            return;
        if(this.reproductionTimer > 0){
            this.reproductionTimer --;
        }

        if(asleep == true ||currentState == AnimalState.SLEEPING){
            return;
        }
        //kun mr. alfa må bygge hule hvis flokken ikke har en
        if(pack.getAlpha() == this && pack.getHome() == null){
            this.dig(world);
        }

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
        if(isInfected) 
        return new DisplayInformation(Color.BLUE, "wolf-fungi");
    
        return new DisplayInformation(Color.BLUE, "wolf");
    }
}


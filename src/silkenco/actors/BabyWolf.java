package silkenco.actors;

import itumulator.world.Location;
import itumulator.world.World;
import silkenco.enums.AnimalState;

import java.awt.Color;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;

public class BabyWolf extends Wolf implements DynamicDisplayInformationProvider{
    public BabyWolf(WolfPack pack, boolean isInfected){
        super(0, pack, isInfected);
    }

@Override
protected void behave(World world){
    super.behave(world);
    //is bebe alive
    if(!world.contains(this)){
        return;
    }
    //baby skal være udenfor hule for at vokse
    if(currentState != AnimalState.ROAMING
        || !world.isOnTile(this)){
        return;
    }
    //baby vokser efter 10 steps
    if(this.getAge() >= 10){
        this.grow(world);
    }

    //baby speedageing hvis der ikke er en alfa
    else if(pack.getAlpha() == null && isOldestBaby()){
        this.grow(world);
    }
}

    private boolean isOldestBaby(){

        BabyWolf oldest = null;
        for(Wolf wolf : pack.getMembers()){

            if(wolf instanceof BabyWolf){

                BabyWolf baby = (BabyWolf) wolf;

                // gemme ældste bebe
                if(oldest == null || baby.getAge() > oldest.getAge()){
                    oldest = baby;
                }
            }
        }
        return oldest == this;
    }

    private void grow(World world){
        if(!world.isOnTile(this)){
            return;
        }
        // gem nuværende placering
        Location currentLocation = world.getLocation(this);

        //fjern fra world og flokliste
        world.remove(this);
        pack.removeWolf(this);

        //ny woksen i samme flok
        AdultWolf adult = new AdultWolf(pack, this.isInfected);

        //overfør egenskaber til ny body
        adult.setAge(this.getAge());
        adult.setHunger(this.getHunger());
        adult.currentEnergy = this.currentEnergy;
        adult.health = this.health;

        //sæt voksen ulv på samme flise
        world.setTile(currentLocation, adult);

        //slet baby
        world.delete(this);
    }

@Override
public DisplayInformation getInformation(){
    if(isInfected){
        if(currentState == AnimalState.SLEEPING){
            return new DisplayInformation(Color.GREEN, "wolf-fungi-small-sleeping");
        }
        return new DisplayInformation(Color.MAGENTA, "wolf-fungi-small");
    }
    if(currentState == AnimalState.SLEEPING){
        return new DisplayInformation(Color.GREEN, "wolf-small-sleeping");
    }
    return new DisplayInformation(Color.MAGENTA, "wolf-small");
}    
}
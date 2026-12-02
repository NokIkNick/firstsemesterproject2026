package silkenco.actors;

import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.World;
import silkenco.enums.AnimalState;

public class BabyWolf extends Wolf implements DynamicDisplayInformationProvider {
    public BabyWolf(WolfPack pack, boolean isInfected){
        super(0, pack, isInfected);
    }

    @Override
    protected void actNormal(World world){
        super.actNormal(world);

        //er du død
        if(!world.contains(this)){
            return;
        }
        if(currentState != AnimalState.ROAMING
            || !world.isOnTile(this)){
            return;
        }
        //vokser op når den er 10
        if(this.getAge() >= 10){
            this.grow(world);
        }

        // hvis alfa mangler, laver vi speed-aging på ældste baby til at blive alfa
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
    public DisplayInformation getInformation() {
        if(isInfected){
            if(currentState == AnimalState.SLEEPING){
                return new DisplayInformation(Color.gray, "wolf-fungi-small-sleeping");
            }
            return new DisplayInformation(Color.gray, "wolf-fungi-small");
        }
        if(currentState == AnimalState.SLEEPING){
            return new DisplayInformation(Color.gray, "wolf-small-sleeping");
        }
        return new DisplayInformation(Color.gray, "wolf-small");
    }
}

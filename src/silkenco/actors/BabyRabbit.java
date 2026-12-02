package silkenco.actors;

import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;


import itumulator.world.Location;
import itumulator.world.World;
import silkenco.enums.AnimalState;

public class BabyRabbit extends Rabbit implements DynamicDisplayInformationProvider{
    public BabyRabbit(boolean isInfected){
        super(0, isInfected);
    }

    @Override 
    protected void actNormal(World world){
        if(super.getAge() >= 10 && super.currentState == AnimalState.ROAMING){
            this.grow(world);
        }else {
            super.actNormal(world);
        }

    }


    /**
     * Makes the BabyRabbit grow up, saving its location, removing it, then replacing it with an AdultRabbit, finally deleting the BabyRabbit for good. 
     * @param world
     */
    private void grow(World world){ 
        Location currentLocation = world.getLocation(this);
        world.remove(this);
        AdultRabbit a = new AdultRabbit(this.isInfected);
        world.setTile(currentLocation, a);
        a.setHome(homeHole);
        world.delete(this);
    }

    @Override
    public DisplayInformation getInformation() {
        if(isInfected){
            if(currentState == AnimalState.SLEEPING){
                return new DisplayInformation(Color.red, "rabbit-fungi-small-sleeping");
            }
            return new DisplayInformation(Color.red, "rabbit-fungi-small");
        }
        if(currentState == AnimalState.SLEEPING){
            return new DisplayInformation(Color.red, "rabbit-small-sleeping");
        }
        return new DisplayInformation(Color.red, "rabbit-small");
    }
}

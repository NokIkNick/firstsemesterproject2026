package silkenco.actors;

import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;

public class BerryBush implements Actor, DynamicDisplayInformationProvider {

    private boolean hasBerries = true;
    private final int GROWTH_COOLDOWN = 20;
    private int growthCountdown = GROWTH_COOLDOWN;
    private final int HUNGER_TO_REPLENISH = 10;

    @Override
    public void act(World world) {
        if(hasBerries) return;


        this.growthCountdown--;

        if(growthCountdown <= 0){
            growBerries();
        }
        
    }

    private void growBerries(){
        this.hasBerries = !this.hasBerries;
        this.growthCountdown = this.GROWTH_COOLDOWN;
    }

    /**
     * Eats the berries off the bush.
     * @return how much hunger the berries replenish.
     */
    public int eat(){
        if(!hasBerries) throw new RuntimeException("Berries aren't grown");

        this.hasBerries = false;
        return HUNGER_TO_REPLENISH;
    }

    public boolean hasBerries(){
        return hasBerries;
    }

    public int getHungerToReplenish(){
        return HUNGER_TO_REPLENISH;
    }

    @Override
    public DisplayInformation getInformation() {
        if(hasBerries) return new DisplayInformation(Color.BLUE, "bush-berries");

        return new DisplayInformation(Color.MAGENTA, "bush");
    }
    
}

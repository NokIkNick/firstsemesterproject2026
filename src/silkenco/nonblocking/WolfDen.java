package silkenco.nonblocking;
import itumulator.simulator.*;
import itumulator.world.*;
import silkenco.actors.*;

import java.util.*;

public class WolfDen implements NonBlocking {
    private List<Wolf> WolvesAtHome; 
    private Location location;
    private WolfPack pack;

    public WolfDen(WolfPack pack){
        //flok der ejer hule
        this.pack = pack; 
        //hvilke uæve er hjemme
        WolvesAtHome = new ArrayList<>();

    }
    //Ulv bygger en hule
    public void makeDen(Location location, World world){
        this.location = location; 
        //placerer hule
        world.setTile(location, this);

    }
    //gør så ulv/ulveflok hører til hulen. 
    public void addToDen(Wolf wolf){
        //hvis ulv hører til flok og ikk er på listen over beboere
        if(pack.getMembers().contains(wolf) && !WolvesAtHome.contains(wolf)){
            WolvesAtHome.add(wolf);
        }
    }
    //gør så ulv(e) ikke længere tilhører hulen aka dør 
    public void removeFromDen(Wolf wolf){
        WolvesAtHome.remove(wolf);
    }
    //Går ud af hulen
    public void leaveDen(Wolf wolf, World world){
        //er ulven allerede i hulen lol
        if(WolvesAtHome.contains(wolf)){
            return;
        }

        //kan jeg komme ud af døren
        if(!world.isTileEmpty(location)){
            return;
        }
        //teleport
        world.setTile(location, world);
        removeFromDen(wolf);
    }
    //Går ind i hulen
    public void enterDen(Wolf wolf, World world){
        //hører ulv til hulens flok
        if(!pack.getMembers().contains(wolf)){
            return;
        }
        //er ulven allerede i hulen lol
        if(WolvesAtHome.contains(wolf)){
            return;
        }

        //findes ulv i verden
        if(!world.contains(wolf)){
            return; 
        }

        //står ulv på indgang
        if(!location.equals(world.getLocation(wolf))){
            return;
        }

        //teleportationn
        world.remove(wolf);
        addToDen(wolf);
    }
    //Find medlemmer af hulen
    public List<Wolf> getWolves(){
        return WolvesAtHome;
    }
    //så ulve kan gå hjem og lave unger 
    public Location getLocation(){
        return this.location;
    }

    public WolfPack getPack(){
        return this.pack;
    }
}

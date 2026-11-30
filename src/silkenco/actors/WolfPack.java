package silkenco.actors;

import silkenco.nonblocking.WolfDen;
import java.util.*;

public class WolfPack {
    private List<Wolf> members = new ArrayList<>();
    private Rabbit target; 
    private AdultWolf alpha;
    private WolfDen home;

    public void addWolf(Wolf wolf){

        if(alpha == null && wolf instanceof AdultWolf){
            this.setAlpha((AdultWolf) wolf);
        }
        members.add(wolf);
    }

    public void setAlpha(AdultWolf wolf){
        this.alpha = wolf;
    }

    public List<Wolf> getMembers(){
        return members;
    }

    public Rabbit getTarget(){
        return target; 
    }

    public void chooseTarget(Rabbit target){
        this.target = target; 
    }

    public Wolf getAlpha(){
        return alpha;
    }
    public void removeWolf(Wolf wolf) {
        members.remove(wolf);

        if (wolf == alpha) {
         alpha = null;

         for (Wolf member : members) {
             if (member instanceof AdultWolf) {
                 setAlpha((AdultWolf) member);
                    break;
                }
        }
        }
    }

    public WolfDen getHome(){
        return this.home;
    }

    public void setHome(WolfDen home){
        this.home = home; 
    }

}

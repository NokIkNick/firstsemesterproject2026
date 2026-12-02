import itumulator.executable.Program;
import itumulator.world.Location;
import itumulator.world.World;
import silkenco.util.WorldBuilder;
import silkenco.util.io.FileIO;
import silkenco.util.io.WorldInfo;
import silkenco.actors.*;
import silkenco.nonblocking.*;


public class Main {

    static WorldBuilder worldBuilder = new WorldBuilder();
    static FileIO fileIO = new FileIO();

    public static void main(String[] args) {
        WorldInfo worldInfo = fileIO.read("tf2-1.txt");
        Program program = worldBuilder.buildProgram(worldInfo.size(), 800, 1000);
        
        worldBuilder.buildWorld(program.getWorld(), worldInfo);

        program.show();
        while(true){
            program.simulate();
        }
    }



}
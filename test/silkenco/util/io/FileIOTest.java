package silkenco.util.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import itumulator.world.Location;

public class FileIOTest {

    FileIO fileIO = new FileIO();
    Path tempFile;

    //Sletter testfilen igen, så data mappen ikke bliver fyldt op.
    @AfterEach
    public void cleanup() throws IOException {
        if (tempFile != null) {
            Files.deleteIfExists(tempFile);
        }
    }

    @Test
    public void readReturnsSizeAndObjects() {
        WorldInfo info = fileIO.read("t1-1a.txt");

        assertEquals(5, info.size());
        assertEquals(1, info.spawns().size());

        SpawnInfo grass = info.spawns().get(0);
        assertEquals("grass", grass.type());
        assertEquals(3, grass.min());
        assertEquals(3, grass.max());
        assertFalse(grass.hasLocation());
    }

    @Test
    public void readParsesRange() {
        SpawnInfo grass = fileIO.read("t1-1c.txt").spawns().get(0);

        assertEquals(20, grass.min());
        assertEquals(30, grass.max());
    }

    @Test
    public void readKeepsDuplicateTypes() {
        WorldInfo info = fileIO.read("tf2-1.txt");

        assertEquals(4, info.spawns().size());
        assertEquals("wolf", info.spawns().get(0).type());
        assertEquals("wolf", info.spawns().get(1).type());
    }

    @Test
    public void readParsesLocation() {
        SpawnInfo bear = fileIO.read("t2-4a.txt").spawns().get(0);

        assertTrue(bear.hasLocation());
        assertEquals(new Location(3, 5), bear.location());
    }

    @Test
    public void readWithoutLocationGivesNull() {
        SpawnInfo rabbit = fileIO.read("t1-2a.txt").spawns().get(0);

        assertNull(rabbit.location());
    }

    @Test
    public void readMissingFileThrows() {
        assertThrows(UncheckedIOException.class, () -> fileIO.read("does-not-exist.txt"));
    }

    @Test
    public void readSkipsBlankLines() throws IOException {
        WorldInfo info = fileIO.read(writeFile("4\n\ngrass 2\n   \nrabbit 1-3\n"));

        //Kun de to linjer med indhold bliver til SpawnInfo.
        assertEquals(4, info.size());
        assertEquals(2, info.spawns().size());
        assertEquals("rabbit", info.spawns().get(1).type());
    }

    @Test
    public void readEmptyFileThrows() throws IOException {
        String filename = writeFile("");

        assertThrows(IllegalArgumentException.class, () -> fileIO.read(filename));
    }

    @Test
    public void readInvalidLineThrows() throws IOException {
        //For mange dele på linjen.
        String filename = writeFile("5\nbear 1 (3,5) ekstra\n");

        assertThrows(IllegalArgumentException.class, () -> fileIO.read(filename));
    }

    //Laver en midlertidig fil i data mappen, da FileIO altid læser derfra.
    private String writeFile(String content) throws IOException {
        tempFile = Files.createTempFile(Path.of("data"), "test", ".txt");
        Files.writeString(tempFile, content);
        return tempFile.getFileName().toString();
    }
}

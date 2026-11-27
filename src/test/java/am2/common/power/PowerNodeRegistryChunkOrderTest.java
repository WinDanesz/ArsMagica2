package am2.common.power;

import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.Test;

import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Power node data is kept in a TreeMap keyed by chunk. If the chunk ordering is not a total order,
 * lookups miss existing chunks and the registry replaces their stored etherium with an empty entry.
 */
public class PowerNodeRegistryChunkOrderTest {

    @Test
    public void everyChunkInAGridCanBeFoundAgain() {
        TreeMap<ChunkPos, Integer> map = new TreeMap<>(PowerNodeRegistry.CHUNK_ORDER);
        for (int x = -4; x <= 4; x++)
            for (int z = -4; z <= 4; z++)
                map.put(new ChunkPos(x, z), x * 100 + z);

        assertEquals(81, map.size());
        for (int x = -4; x <= 4; x++)
            for (int z = -4; z <= 4; z++)
                assertEquals(Integer.valueOf(x * 100 + z), map.get(new ChunkPos(x, z)), "chunk " + x + "," + z);
    }

    @Test
    public void orderIsAntisymmetric() {
        ChunkPos a = new ChunkPos(1, 0);
        ChunkPos b = new ChunkPos(0, 1);
        assertEquals(-Integer.signum(PowerNodeRegistry.CHUNK_ORDER.compare(b, a)),
                Integer.signum(PowerNodeRegistry.CHUNK_ORDER.compare(a, b)));
    }
}

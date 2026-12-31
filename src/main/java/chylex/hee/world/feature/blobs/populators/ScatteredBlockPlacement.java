package chylex.hee.world.feature.blobs.populators;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import chylex.hee.system.util.BlockPosM;
import chylex.hee.world.feature.util.DecoratorFeatureGenerator;

final class ScatteredBlockPlacement {

    private ScatteredBlockPlacement() {}

    static void generate(DecoratorFeatureGenerator gen, Random rand, int blocks, int minAttempts, int maxAttempts,
            boolean knownBlockLocations, int visiblePlacementAttempts, Block block, int metadata) {
        List<BlockPosM> locs = knownBlockLocations ? gen.getUsedLocations() : null;

        for (int attempt = 0, attempts = minAttempts + rand.nextInt(maxAttempts - minAttempts + 1), x, y,
                z; attempt < attempts && blocks > 0; attempt++) {
            if (knownBlockLocations) {
                if (locs.isEmpty()) return;

                BlockPosM loc = locs.get(rand.nextInt(locs.size()));
                x = loc.x;
                y = loc.y;
                z = loc.z;
            } else {
                x = rand.nextInt(32) - 16;
                y = rand.nextInt(32) - 16;
                z = rand.nextInt(32) - 16;
            }

            if (gen.getBlock(x, y, z) == Blocks.end_stone) {
                if (visiblePlacementAttempts > 0) {
                    int origX = x, origY = y, origZ = z;

                    for (int airAttempt = 0; airAttempt <= visiblePlacementAttempts; airAttempt++) {
                        if (gen.getBlock(x, y, z) == Blocks.end_stone && gen.isAirAdjacent(x, y, z)) break;

                        if (airAttempt == visiblePlacementAttempts) {
                            x = origX;
                            y = origY;
                            z = origZ;
                            break;
                        }

                        x += rand.nextInt(6) - 3;
                        y += rand.nextInt(6) - 3;
                        z += rand.nextInt(6) - 3;
                    }
                }

                gen.setBlock(x, y, z, block, metadata);
                --blocks;
            }
        }
    }
}

package chylex.hee.world.feature.blobs.populators;

import java.util.Random;

import net.minecraft.block.Block;

import chylex.hee.world.feature.blobs.BlobPopulator;
import chylex.hee.world.feature.util.DecoratorFeatureGenerator;
import chylex.hee.world.util.IRandomAmount;

public class BlobPopulatorOreScattered extends BlobPopulator {

    private Block ore;
    private IRandomAmount blockAmountGen = IRandomAmount.exact;
    private byte minAttempts, maxAttempts, minBlockAmount, maxBlockAmount, visiblePlacementAttempts;
    private boolean knownBlockLocations;

    public BlobPopulatorOreScattered(int weight) {
        super(weight);
    }

    public BlobPopulatorOreScattered block(Block ore) {
        this.ore = ore;
        return this;
    }

    public BlobPopulatorOreScattered attempts(int minAttempts, int maxAttempts) {
        this.minAttempts = (byte) minAttempts;
        this.maxAttempts = (byte) maxAttempts;
        return this;
    }

    public BlobPopulatorOreScattered blockAmount(IRandomAmount blockAmountGen, int minBlockAmount, int maxBlockAmount) {
        this.blockAmountGen = blockAmountGen;
        this.minBlockAmount = (byte) minBlockAmount;
        this.maxBlockAmount = (byte) maxBlockAmount;
        return this;
    }

    /**
     * Amount of attempts per block to find a spot adjacent to air. After the attempts run out, it will choose the first
     * location found.
     */
    public BlobPopulatorOreScattered visiblePlacementAttempts(int visiblePlacementAttempts) {
        this.visiblePlacementAttempts = (byte) visiblePlacementAttempts;
        return this;
    }

    /**
     * Populator will know all generated blocks and use those to place ores, attempt amount will still have an effect in
     * cases when the random block is not End Stone.
     */
    public BlobPopulatorOreScattered knownBlockLocations() {
        this.knownBlockLocations = true;
        return this;
    }

    @Override
    public void generate(DecoratorFeatureGenerator gen, Random rand) {
        int blocks = blockAmountGen.generate(rand, minBlockAmount, maxBlockAmount);
        ScatteredBlockPlacement.generate(
                gen,
                rand,
                blocks,
                minAttempts,
                maxAttempts,
                knownBlockLocations,
                visiblePlacementAttempts,
                ore,
                0);
    }

}

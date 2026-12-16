package fr.iglee42.compressedbox.config;

import fr.iglee42.compressedbox.CompressedBox;

public interface CConfig {

    static CConfig get(){
        return CompressedBox.getConfig();
    }


    int chunkLoaderChargeDuration();

    boolean chunkLoaderWorksEverywhere();

    boolean enableInfiniteChunkLoaderRecipe();
    float beaconDestroyChance();

}

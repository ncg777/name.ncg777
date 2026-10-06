package name.ncg777.computing.graphics;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import name.ncg777.maths.enumerations.MixedRadixEnumeration;

public class ColorSequence {
    public static final int MAX_RGB = 255;
    private final Color[] colors;

    public ColorSequence(int minNbColors) {
        int nbsubdiv = (int) Math.ceil(Math.cbrt(minNbColors));
        int nbboundaries = nbsubdiv + 1;
        int total = nbboundaries * nbboundaries * nbboundaries;
        double deltaLevel = (double) MAX_RGB / nbsubdiv;

        // Group coordinates directly into 8 level buckets
        @SuppressWarnings("unchecked")
        List<int[]>[] levelBuckets = new List[8];
        for (int i = 0; i < 8; i++) {
            levelBuckets[i] = new ArrayList<>();
        }

        int[] base = {nbboundaries, nbboundaries, nbboundaries};
        MixedRadixEnumeration mre = new MixedRadixEnumeration(base);

        while (mre.hasMoreElements()) {
            int[] triple = mre.nextElement();
            
            // Find max value
            int max = Math.max(triple[0], Math.max(triple[1], triple[2]));

            // Compute level bitmask using bit shifting
            int lv = 0;
            for (int j = 0; j < 3; j++) {
                if (triple[j] == max) {
                    lv |= (1 << j);
                }
            }
            levelBuckets[lv].add(triple);
        }

        // Interleave levels round-robin safely
        colors = new Color[total];
        int colorIdx = 0;
        int bucketIdx = 0;
        int[] bucketPointers = new int[8];

        while (colorIdx < total) {
            List<int[]> currentBucket = levelBuckets[bucketIdx];
            int ptr = bucketPointers[bucketIdx];

            if (ptr < currentBucket.size()) {
                int[] c = currentBucket.get(ptr);
                colors[colorIdx++] = new Color(
                    mapLevel(c[0], nbsubdiv, deltaLevel),
                    mapLevel(c[1], nbsubdiv, deltaLevel),
                    mapLevel(c[2], nbsubdiv, deltaLevel)
                );
                bucketPointers[bucketIdx]++;
            }

            bucketIdx = (bucketIdx + 1) % 8;
        }
    }

    private int mapLevel(int x, int nbsubdiv, double deltaLevel) {
        return (int) Math.round((nbsubdiv - x) * deltaLevel);
    }

    public Color get(int i) {
        return colors[i];
    }

    public int size() {
        return colors.length;
    }
}
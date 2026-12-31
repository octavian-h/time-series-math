/*
 * Copyright 2015 Octavian Hasna
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ro.hasna.ts.math.representation.mp;

import org.hipparchus.complex.Complex;
import org.hipparchus.exception.LocalizedCoreFormats;
import org.hipparchus.exception.MathIllegalArgumentException;
import org.hipparchus.transform.DftNormalization;
import org.hipparchus.transform.FastFourierTransformer;
import org.hipparchus.transform.TransformType;
import org.hipparchus.util.FastMath;
import ro.hasna.ts.math.stat.BothWaySummaryStatistics;

import java.io.Serial;
import java.io.Serializable;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Useful methods used by full and self join matrix profile algorithms.
 *
 * @since 0.17
 */
public abstract class AbstractMatrixProfileTransformer implements Serializable {
    @Serial
    private static final long serialVersionUID = -4758909899130005950L;

    protected final int window;
    protected final double exclusionZonePercentage;
    protected final boolean useNormalization;
    private Long seed;

    /**
     * Sets the seed for the random processing order, making intermediate results reproducible.
     * Without a seed, every transformation uses a different order.
     *
     * @param seed the seed
     */
    public void setSeed(long seed) {
        this.seed = seed;
    }

    /**
     * Creates a new instance of this class with normalization enabled and an exclusion zone of 25%.
     *
     * @param window the length of the window
     * @throws MathIllegalArgumentException if window is lower than 4
     */
    public AbstractMatrixProfileTransformer(int window) {
        this(window, 0.25, true);
    }

    /**
     * @param window                  the length of the window
     * @param exclusionZonePercentage percentage of window that should be excluded at distance profile computing
     * @param useNormalization        flag to use Z-Normalization
     * @throws MathIllegalArgumentException if window is lower than 1
     */
    public AbstractMatrixProfileTransformer(int window, double exclusionZonePercentage, boolean useNormalization) {
        this.useNormalization = useNormalization;
        if (window < 1) {
            throw new MathIllegalArgumentException(LocalizedCoreFormats.NUMBER_TOO_SMALL, window, 1);
        }

        this.window = window;
        this.exclusionZonePercentage = exclusionZonePercentage;
    }

    /**
     * This method will update bStatistics with last sliding window statistics
     */
    protected void computeFirstNormalizedDistanceProfile(double[] a, BothWaySummaryStatistics aStatistics, double[] b, BothWaySummaryStatistics bStatistics, int skip, int nb, double[] productSums, double[] distanceProfile) {
        if (window > Math.log(b.length)) {
            // O(b.length * log(b.length))
            computeFirstNormalizedDistanceProfileWithFft(a, aStatistics, b, bStatistics, skip, nb, productSums, distanceProfile);
        } else {
            // O(b.length * window)
            computeFirstNormalizedDistanceProfileWithProductSums(a, aStatistics, b, bStatistics, skip, nb, productSums, distanceProfile);
        }
    }

    private void computeFirstNormalizedDistanceProfileWithFft(double[] a, BothWaySummaryStatistics aStatistics, double[] b, BothWaySummaryStatistics bStatistics, int skip, int nb, double[] productSums, double[] distanceProfile) {
        Complex[] transform = computeConvolutionUsingFft(a, 0, b);
        boolean constantA = findConstantWindows(a)[0];
        boolean[] constantB = findConstantWindows(b);
        for (int j = skip; j < nb; j++) {
            if (j > skip) {
                bStatistics.addValue(b[j + window - 1]);
                bStatistics.removeValue(b[j - 1]);
            }

            productSums[j] = transform[j + window - 1].getReal();
            distanceProfile[j] = computeNormalizedDistance(productSums[j], aStatistics, bStatistics, constantA, constantB[j]);
        }
    }

    protected Complex[] computeConvolutionUsingFft(double[] a, int indexA, double[] b) {
        FastFourierTransformer fft = new FastFourierTransformer(DftNormalization.STANDARD);
        int powerOfTwo = Integer.highestOneBit(b.length);
        double[] paddedB = b;
        if (b.length > powerOfTwo) {
            powerOfTwo = powerOfTwo << 1;
            paddedB = new double[powerOfTwo];
            System.arraycopy(b, 0, paddedB, 0, b.length);
        }
        Complex[] transformB = fft.transform(paddedB, TransformType.FORWARD);
        double[] reverseA = new double[transformB.length];
        for (int i = 0; i < window; i++) {
            reverseA[i] = a[indexA + window - 1 - i];
        }
        Complex[] transformA = fft.transform(reverseA, TransformType.FORWARD);
        for (int i = 0; i < transformB.length; i++) {
            transformA[i] = transformA[i].multiply(transformB[i]);
        }
        return fft.transform(transformA, TransformType.INVERSE);
    }

    private void computeFirstNormalizedDistanceProfileWithProductSums(double[] a, BothWaySummaryStatistics first, double[] b, BothWaySummaryStatistics second, int skip, int nb, double[] productSums, double[] distanceProfile) {
        boolean constantA = findConstantWindows(a)[0];
        boolean[] constantB = findConstantWindows(b);
        for (int j = skip; j < nb; j++) {
            if (j > skip) {
                second.addValue(b[j + window - 1]);
                second.removeValue(b[j - 1]);
            }
            double productSum = 0;
            for (int k = 0; k < window; k++) {
                productSum += a[k] * b[k + j];
            }
            productSums[j] = productSum;
            distanceProfile[j] = computeNormalizedDistance(productSums[j], first, second, constantA, constantB[j]);
        }
    }

    /**
     * The values are compared directly because the sliding statistics accumulate rounding errors.
     *
     * @return for every window start index, whether all the values from that window are equal
     */
    protected boolean[] findConstantWindows(double[] values) {
        boolean[] result = new boolean[values.length - window + 1];
        int run = 0;
        for (int i = 0; i < values.length; i++) {
            run = i > 0 && values[i] == values[i - 1] ? run + 1 : 1;
            if (i >= window - 1) {
                result[i - window + 1] = run >= window;
            }
        }
        return result;
    }

    /**
     * A constant window is normalized to zeros.
     */
    protected double computeNormalizedDistance(double productSum, BothWaySummaryStatistics first, BothWaySummaryStatistics second, boolean firstConstant, boolean secondConstant) {
        if (firstConstant || secondConstant) {
            return firstConstant && secondConstant ? 0 : window;
        }
        double distance = 2.0 * window * (1 - (productSum - window * first.getMean() * second.getMean()) / (window * first.getStandardDeviation() * second.getStandardDeviation()));
        // rounding errors can produce a small negative value for identical windows
        return FastMath.max(0, distance);
    }

    protected void computeFirstDistanceProfileWithProductSums(double[] a, double[] b, int skip, int nb, double[] distanceProfile) {
        for (int j = skip; j < nb; j++) {
            double distance = 0;
            for (int k = 0; k < window; k++) {
                distance += (a[k] - b[k + j]) * (a[k] - b[k + j]);
            }
            distanceProfile[j] = distance;
        }
    }

    protected boolean inExclusionZone(int indexA, int indexB, int skip) {
        return Math.abs(indexA - indexB) < skip;
    }

    protected int[] generateRandomIndices(int n) {
        int[] indices = new int[n];
        for (int i = 0; i < n; i++) {
            indices[i] = i;
        }

        Random random = seed == null ? ThreadLocalRandom.current() : new Random(seed);
        // Fisher-Yates shuffle
        for (int i = n - 1; i > 0; i--) {
            int k = random.nextInt(i + 1);
            int aux = indices[i];
            indices[i] = indices[k];
            indices[k] = aux;
        }

        return indices;
    }
}

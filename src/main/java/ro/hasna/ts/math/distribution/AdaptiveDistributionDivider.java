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
package ro.hasna.ts.math.distribution;

import java.io.Serial;

/**
 * Implements the adaptive areas of probability for a given base distribution divider.
 * <p>
 * Reference:
 * Pham N.D., Quang L.L., Tran K.D. (2010)
 * <i>Two Novel Adaptive Symbolic Representations for Similarity Search in Time Series Databases</i>
 * </p>
 *
 * @since 0.6
 */
public class AdaptiveDistributionDivider implements DistributionDivider {
    @Serial
    private static final long serialVersionUID = -4952292138370739914L;
    private final double[][] trainingSet;
    private final DistributionDivider baseDivider;
    private final double threshold;

    /**
     * Creates a new instance of this class with caching enabled and starting from the Normal Distribution breakpoints.
     *
     * @param trainingSet the set of normalized PAA segments for improving the breakpoints
     * @param threshold   the threshold used for terminating the algorithm
     */
    public AdaptiveDistributionDivider(double[][] trainingSet, double threshold) {
        this(trainingSet, threshold, new NormalDistributionDivider());
    }

    /**
     * Creates a new instance of this class.
     *
     * @param trainingSet the set of normalized PAA segments for improving the breakpoints
     * @param threshold   the threshold used for terminating the algorithm
     * @param baseDivider the base distribution divider used for initial breakpoints
     */
    public AdaptiveDistributionDivider(double[][] trainingSet, double threshold, DistributionDivider baseDivider) {
        this.trainingSet = trainingSet;
        this.threshold = threshold;
        this.baseDivider = baseDivider;
    }

    @Override
    public double[] getBreakpoints(int areas) {
        double[] breakpoints = baseDivider.getBreakpoints(areas);

        boolean stop = false;
        double oldDelta = Double.MAX_VALUE;
        double[] sum = new double[breakpoints.length + 1];
        int[] count = new int[breakpoints.length + 1];
        double[] r = new double[breakpoints.length + 1];

        while (!stop) {
            for (int i = 0; i < breakpoints.length + 1; i++) {
                sum[i] = 0;
                count[i] = 0;
            }

            for (double[] row : trainingSet) {
                for (double v : row) {
                    boolean found = false;
                    for (int k = 0; k < breakpoints.length && !found; k++) {
                        double breakpoint = breakpoints[k];
                        if (breakpoint > v) {
                            sum[k] += v;
                            count[k]++;
                            found = true;
                        }
                    }
                    if (!found) {
                        sum[breakpoints.length] += v;
                        count[breakpoints.length]++;
                    }
                }
            }
            for (int i = 0; i < breakpoints.length + 1; i++) {
                r[i] = sum[i] / count[i];
            }
            for (int i = 0; i < breakpoints.length; i++) {
                breakpoints[i] = (r[i] + r[i + 1]) / 2;
            }

            double delta = getDelta(breakpoints, r);

            if ((oldDelta - delta) / oldDelta >= threshold) {
                oldDelta = delta;
            } else {
                stop = true;
            }
        }

        return breakpoints;
    }

    private double getDelta(double[] breakpoints, double[] r) {
        double delta = 0.0;
        for (double[] row : trainingSet) {
            for (double v : row) {
                boolean found = false;
                for (int k = 0; k < breakpoints.length && !found; k++) {
                    double breakpoint = breakpoints[k];
                    if (breakpoint > v) {
                        double aux = v - r[k];
                        delta += aux * aux;
                        found = true;
                    }
                }
                if (!found) {
                    double aux = v - r[breakpoints.length];
                    delta += aux * aux;
                }
            }
        }
        return delta;
    }
}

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
package ro.hasna.ts.math.ml.distance;

import org.apache.commons.math3.exception.OutOfRangeException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.hasna.ts.math.ml.distance.util.DistanceTester;
import ro.hasna.ts.math.normalization.ZNormalizer;
import ro.hasna.ts.math.util.FileUtil;
import ro.hasna.ts.math.util.TimeSeriesPrecision;

import java.util.Locale;
import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class DynamicTimeWarpingDistanceTest {
    private DynamicTimeWarpingDistance distance;

    @BeforeEach
    public void setUp() {
        distance = new DynamicTimeWarpingDistance();
    }

    @AfterEach
    public void tearDown() {
        distance = null;
    }

    @Test
    public void testConstructor1() {
        Throwable exception = assertThrows(OutOfRangeException.class, () -> new DynamicTimeWarpingDistance(2, null));
        assertThat(exception.getMessage()).contains("2 out of [0, 1] range");
    }

    @Test
    public void testConstructor2() {
        Throwable exception = assertThrows(OutOfRangeException.class, () -> new DynamicTimeWarpingDistance(-0.5, null));
        assertThat(exception.getMessage()).contains("-0.5 out of [0, 1] range");
    }

    @Test
    public void testShortSeries() {
        double[] v = {1, 2};

        Assertions.assertEquals(0, distance.compute(v, v), TimeSeriesPrecision.EPSILON);
    }

    @Test
    public void testBandWiderThanSeries() {
        DynamicTimeWarpingDistance fullBand = new DynamicTimeWarpingDistance(1, null);

        Assertions.assertEquals(1, fullBand.compute(new double[]{1, 2, 3}, new double[]{1, 2, 4}), TimeSeriesPrecision.EPSILON);
    }

    @Test
    public void testTriangleInequality() throws Exception {
        new DistanceTester().withGenericDistanceMeasure(distance)
                .testTriangleInequality();
    }

    @Test
    public void testEquality() throws Exception {
        new DistanceTester().withGenericDistanceMeasure(distance)
                .testEquality();
    }

    @Test
    public void testOverflow() throws Exception {
        new DistanceTester().withGenericDistanceMeasure(distance)
                .withVectorLength(128)
                .withCutOffValue(2)
                .testOverflowSquare();
    }

    @Test
    public void testResult() {
        new DistanceTester().withGenericDistanceMeasure(distance)
                .withVectorLength(128)
                .withCutOffValue(3)
                .withExpectedResult(2.0840142540417594)
                .testResultSquare();
    }

    @Test
    public void testResultSmall() {
        double[] a = {3, 2, 1};
        double[] b = {2, 1, 0};

        double result = distance.compute(a, b);

        Assertions.assertEquals(0, result, TimeSeriesPrecision.EPSILON);
    }

    @Test
    public void testResultLarge() {
        DynamicTimeWarpingDistance dtw = new DynamicTimeWarpingDistance(0.05, null);
        int m = 128;
        ZNormalizer normalizer = new ZNormalizer();

        Scanner dataScanner = new Scanner(FileUtil.data1m()).useLocale(Locale.ENGLISH);
        double[] data = new double[m];
        double[] copy = new double[m];
        for (int i = 0; i < m && dataScanner.hasNextDouble(); i++) {
            data[i] = dataScanner.nextDouble();
        }

        Scanner queryScanner = new Scanner(FileUtil.query128()).useLocale(Locale.ENGLISH);
        double[] query = new double[m];
        for (int i = 0; i < m && queryScanner.hasNextDouble(); i++) {
            query[i] = queryScanner.nextDouble();
        }
        query = normalizer.normalize(query);

        double min = Double.POSITIVE_INFINITY;
        int posMin = 0;
        int n = 0;
//        long duration = 0;
        while (dataScanner.hasNextDouble()) {
            System.arraycopy(data, 1, copy, 0, m - 1);
            copy[m - 1] = dataScanner.nextDouble();
            double[] normalizedCopy = normalizer.normalize(copy);

//            long start = System.currentTimeMillis();
            double d = dtw.compute(normalizedCopy, query, min);
//            duration += System.currentTimeMillis() - start;

            if (d < min) {
                min = d;
                posMin = n;
            }

            data = copy;
            n++;
        }

//        System.out.println("duration=" + duration);

        Assertions.assertEquals(756561, posMin);
        Assertions.assertEquals(3.775620905705185, min, TimeSeriesPrecision.EPSILON);
    }
}
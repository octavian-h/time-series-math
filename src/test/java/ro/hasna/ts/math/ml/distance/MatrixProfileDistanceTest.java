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

import org.apache.commons.math3.ml.distance.EuclideanDistance;
import org.apache.commons.math3.util.FastMath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.hasna.ts.math.ml.distance.util.DistanceTester;
import ro.hasna.ts.math.normalization.ZNormalizer;
import ro.hasna.ts.math.representation.mp.MatrixProfileTransformer;
import ro.hasna.ts.math.util.FileUtil;
import ro.hasna.ts.math.util.TimeSeriesPrecision;

import java.util.Locale;
import java.util.Scanner;

public class MatrixProfileDistanceTest {
    private MatrixProfileDistance distance;

    @BeforeEach
    public void setUp() {
        distance = new MatrixProfileDistance(32);
    }

    @AfterEach
    public void tearDown() {
        distance = null;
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
    public void testResult() {
        double[] a = {1, 2, 3, 82, 69, 54};
        double[] b = {45, 78, 12, 98, 65, 32, 2, 2, 4};

        MatrixProfileDistance tmp = new MatrixProfileDistance(new MatrixProfileTransformer(3, 0, false), 0.05);
        double result = tmp.compute(a, b);

        Assertions.assertEquals(FastMath.sqrt(2), result, TimeSeriesPrecision.EPSILON);
    }

    @Test
    public void testResultSmall() {
        double[] a = {200, 100, 50};
        double[] b = {1, 2, 3};

        MatrixProfileDistance tmp = new MatrixProfileDistance(a.length);
        double result = tmp.compute(a, b);

        ZNormalizer normalizer = new ZNormalizer();
        double[] aNormalize = normalizer.normalize(a);
        double[] bNormalize = normalizer.normalize(b);

        EuclideanDistance ed = new EuclideanDistance();
        double expected = ed.compute(aNormalize, bNormalize);

        Assertions.assertEquals(expected, result, TimeSeriesPrecision.EPSILON);
    }

    @Test
    public void testResultLarge() {
        MatrixProfileDistance mpd = new MatrixProfileDistance(64);
        int m = 128;

        Scanner dataScanner = new Scanner(FileUtil.data100k()).useLocale(Locale.ENGLISH);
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

        double min = Double.POSITIVE_INFINITY;
        int posMin = 0;
        int n = 0;
//        long duration = 0;
        while (dataScanner.hasNextDouble()) {
            System.arraycopy(data, 1, copy, 0, m - 1);
            copy[m - 1] = dataScanner.nextDouble();

//            long start = System.currentTimeMillis();
            double d = mpd.compute(copy, query, min);
//            duration += System.currentTimeMillis() - start;

            if (d < min) {
                min = d;
                posMin = n;
            }

            data = copy;
            n++;
        }

//        System.out.println("duration=" + duration);

        Assertions.assertEquals(48002, posMin);
        Assertions.assertEquals(3.4811675327308373, min, TimeSeriesPrecision.EPSILON);
    }
}
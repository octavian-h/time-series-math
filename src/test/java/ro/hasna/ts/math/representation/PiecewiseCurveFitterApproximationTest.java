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
package ro.hasna.ts.math.representation;

import org.apache.commons.math3.exception.NumberIsTooSmallException;
import org.apache.commons.math3.fitting.AbstractCurveFitter;
import org.apache.commons.math3.fitting.PolynomialCurveFitter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.hasna.ts.math.exception.ArrayLengthIsTooSmallException;
import ro.hasna.ts.math.util.TimeSeriesPrecision;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class PiecewiseCurveFitterApproximationTest {

    private AbstractCurveFitter curveFitter;

    private static void assertMatrixEquals(double[][] expected, double[][] actual, double precision) {
        Assertions.assertEquals(expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) {
            Assertions.assertArrayEquals(expected[i], actual[i], precision);
        }
    }

    @BeforeEach
    public void setUp() {
        curveFitter = PolynomialCurveFitter.create(0).withMaxIterations(2);
    }

    @AfterEach
    public void tearDown() {
        curveFitter = null;
    }

    @Test
    public void testConstructor() {
        Throwable exception = assertThrows(NumberIsTooSmallException.class, () -> new PiecewiseCurveFitterApproximation(0, curveFitter));
        assertThat(exception.getMessage()).contains("0 is smaller than the minimum (1)");
    }

    @Test
    public void testTransformMoreSegmentsThanValues() {
        Throwable exception = assertThrows(ArrayLengthIsTooSmallException.class, () -> {

            PiecewiseCurveFitterApproximation pcfa = new PiecewiseCurveFitterApproximation(4, curveFitter);
            double[] v = {1, 2, 3};

            pcfa.transform(v);
        });
        assertThat(exception.getMessage()).contains("3 is smaller than the minimum (4)");
    }

    @Test
    public void testTransformStrict() {
        PiecewiseCurveFitterApproximation pcfa = new PiecewiseCurveFitterApproximation(2, curveFitter);
        double[] v = {1, 2, 3, 4, 5, 6};
        double[][] expected = {{2.0}, {5.0}};

        double[][] result = pcfa.transform(v);

        assertMatrixEquals(expected, result, TimeSeriesPrecision.EPSILON);
    }

    @Test
    public void testTransformFractionalPartition1() {
        PiecewiseCurveFitterApproximation pcfa = new PiecewiseCurveFitterApproximation(2, curveFitter);
        double[] v = {1, 2, 3, 4, 5, 6, 7};
        double[][] expected = {{8 / 3.5}, {20 / 3.5}};

        double[][] result = pcfa.transform(v);

        assertMatrixEquals(expected, result, TimeSeriesPrecision.EPSILON);
    }

    @Test
    public void testTransformFractionalPartition2() {
        PiecewiseCurveFitterApproximation pcfa = new PiecewiseCurveFitterApproximation(5, curveFitter);
        double[] v = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13};
        double[][] expected = {{24.0 / 13}, {57.0 / 13}, {91.0 / 13}, {125.0 / 13}, {158.0 / 13}};

        double[][] result = pcfa.transform(v);

        assertMatrixEquals(expected, result, TimeSeriesPrecision.EPSILON);
    }

    @Test
    public void testTransformFractionalPartition3() {
        PiecewiseCurveFitterApproximation pcfa = new PiecewiseCurveFitterApproximation(13, curveFitter);
        double[] v = new double[523];
        for (int i = 0; i < 523; i++) {
            v[i] = 1.0;
        }
        double[][] expected = new double[13][1];
        for (int i = 0; i < 13; i++) {
            expected[i][0] = 1;
        }

        double[][] result = pcfa.transform(v);

        assertMatrixEquals(expected, result, TimeSeriesPrecision.EPSILON);
    }
}
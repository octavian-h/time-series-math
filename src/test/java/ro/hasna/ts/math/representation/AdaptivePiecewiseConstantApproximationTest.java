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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ro.hasna.ts.math.exception.ArrayLengthIsTooSmallException;
import ro.hasna.ts.math.type.MeanLastPair;
import ro.hasna.ts.math.util.TimeSeriesPrecision;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class AdaptivePiecewiseConstantApproximationTest {

    @Test
    public void testConstructor() {
        Throwable exception = assertThrows(NumberIsTooSmallException.class, () -> new AdaptivePiecewiseConstantApproximation(0));
        assertThat(exception.getMessage()).contains("0 is smaller than the minimum (1)");
    }

    @Test
    public void testTransformMoreSegmentsThanValues() {
        Throwable exception = assertThrows(ArrayLengthIsTooSmallException.class, () -> {

            AdaptivePiecewiseConstantApproximation apca = new AdaptivePiecewiseConstantApproximation(4);
            double[] v = {1, 2, 3};

            apca.transform(v);
        });
        assertThat(exception.getMessage()).contains("3 is smaller than the minimum (8)");
    }

    @Test
    public void testTransform() {
        AdaptivePiecewiseConstantApproximation apca = new AdaptivePiecewiseConstantApproximation(3);
        double[] v = {1, 1, 4, 5, 1, 0, 1, 2, 1};

        MeanLastPair[] result = apca.transform(v);

        Assertions.assertEquals(1, result[0].getMean(), TimeSeriesPrecision.EPSILON);
        Assertions.assertEquals(2, result[0].getLast());
        Assertions.assertEquals(4.5, result[1].getMean(), TimeSeriesPrecision.EPSILON);
        Assertions.assertEquals(4, result[1].getLast());
        Assertions.assertEquals(1, result[2].getMean(), TimeSeriesPrecision.EPSILON);
        Assertions.assertEquals(9, result[2].getLast());
    }

    @Test
    public void testTransformOddLength() {
        AdaptivePiecewiseConstantApproximation apca = new AdaptivePiecewiseConstantApproximation(2);
        double[] v = {1, 1, 2, 3, 7};

        MeanLastPair[] result = apca.transform(v);

        Assertions.assertEquals(4, result[1].getMean(), TimeSeriesPrecision.EPSILON);
        Assertions.assertEquals(5, result[1].getLast());
    }

    @Test
    public void testTransformWithEqualErrors() {
        AdaptivePiecewiseConstantApproximation apca = new AdaptivePiecewiseConstantApproximation(3);
        double[] v = {1, 1, 1, 1, 5, 9, 2, 2, 2, 2};

        MeanLastPair[] result = apca.transform(v);

        Assertions.assertEquals(4, result[0].getLast());
        Assertions.assertEquals(7, result[1].getMean(), TimeSeriesPrecision.EPSILON);
        Assertions.assertEquals(6, result[1].getLast());
        Assertions.assertEquals(10, result[2].getLast());
    }

    @Test
    public void testTransformWithoutApproximation() {
        AdaptivePiecewiseConstantApproximation apca = new AdaptivePiecewiseConstantApproximation(3, false);
        double[] v = {1, 1, 4, 5, 1, 0, 1, 2, 1};

        MeanLastPair[] result = apca.transform(v);

        Assertions.assertEquals(1, result[0].getMean(), TimeSeriesPrecision.EPSILON);
        Assertions.assertEquals(2, result[0].getLast());
        Assertions.assertEquals(4.5, result[1].getMean(), TimeSeriesPrecision.EPSILON);
        Assertions.assertEquals(4, result[1].getLast());
        Assertions.assertEquals(1, result[2].getMean(), TimeSeriesPrecision.EPSILON);
        Assertions.assertEquals(9, result[2].getLast());
    }
}
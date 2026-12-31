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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.hasna.ts.math.ml.distance.util.DistanceTester;


public abstract class MinkowskiDistanceAdapterTest {
    protected GenericDistanceMeasure<double[]> distance;
    protected int vectorLength = 100;
    protected double offset;
    protected double overflowCutOffValue;
    protected double normalCutOffValue;
    protected double expectedResult;
    private DistanceTester distanceTester;

    @BeforeEach
    public void setUp() {
        distanceTester = new DistanceTester().withGenericDistanceMeasure(distance);
    }

    @AfterEach
    public void tearDown() {
        distanceTester = null;
    }

    @Test
    public void testTriangleInequality() {
        distanceTester.testTriangleInequality();
    }

    @Test
    public void testEquality() {
        distanceTester.testEquality();
    }

    @Test
    public void testOverflow() {
        distanceTester.withVectorLength(vectorLength)
                .withOffset(offset)
                .withCutOffValue(overflowCutOffValue)
                .testOverflowAdditive();
    }

    @Test
    public void testResult() {
        distanceTester.withVectorLength(vectorLength)
                .withOffset(offset)
                .withCutOffValue(normalCutOffValue)
                .withExpectedResult(expectedResult)
                .testResultAdditive();
    }
}
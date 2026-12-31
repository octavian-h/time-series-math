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

import org.apache.commons.math3.exception.NumberIsTooLargeException;
import org.apache.commons.math3.exception.NumberIsTooSmallException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.hasna.ts.math.util.TimeSeriesPrecision;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UniformDistributionDividerTest {

    private UniformDistributionDivider divider;

    @BeforeEach
    public void setUp() {
        divider = new UniformDistributionDivider(-1, 1);
    }

    @AfterEach
    public void tearDown() {
        divider = null;
    }

    @Test
    public void testConstructor() {
        Throwable exception = assertThrows(NumberIsTooLargeException.class, () -> new UniformDistributionDivider(4, 3));
        assertThat(exception.getMessage()).contains("4 is larger than the maximum (3)");
    }

    @Test
    public void testGetBreakpointsWithException() {
        Throwable exception = assertThrows(NumberIsTooSmallException.class, () -> divider.getBreakpoints(1));
        assertThat(exception.getMessage()).contains("1 is smaller than the minimum (2)");
    }

    @Test
    public void testGetBreakpoints1() {
        double[] expected = {-1.0 / 3, 1.0 / 3};
        double[] v = divider.getBreakpoints(3);

        Assertions.assertArrayEquals(expected, v, TimeSeriesPrecision.EPSILON);
    }

    @Test
    public void testGetBreakpoints2() {
        double[] expected = {-1.0 / 2, 0, 1.0 / 2};
        double[] v = divider.getBreakpoints(4);

        Assertions.assertArrayEquals(expected, v, TimeSeriesPrecision.EPSILON);
    }
}
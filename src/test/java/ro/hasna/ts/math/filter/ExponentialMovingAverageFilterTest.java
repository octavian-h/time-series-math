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
package ro.hasna.ts.math.filter;

import org.hipparchus.exception.MathIllegalArgumentException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ExponentialMovingAverageFilterTest {

    @Test
    public void testConstructor1() {
        Throwable exception = assertThrows(MathIllegalArgumentException.class, () -> new ExponentialMovingAverageFilter(2));
        assertThat(exception.getMessage()).contains("2 out of (0, 1) range");
    }

    @Test
    public void testConstructor2() {
        Throwable exception = assertThrows(MathIllegalArgumentException.class, () -> new ExponentialMovingAverageFilter(0));
        assertThat(exception.getMessage()).contains("0 out of (0, 1) range");
    }

    @Test
    public void testConstructor3() {
        Throwable exception = assertThrows(MathIllegalArgumentException.class, () -> new ExponentialMovingAverageFilter(1));
        assertThat(exception.getMessage()).contains("1 out of (0, 1) range");
    }

    @Test
    public void testFilter() {
        double[] v = {1, 1, 2, 2, 3, 3, 4, 4, 5};
        double[] expected = {1, 1, 1.8, 1.96, 2.792, 2.9584, 3.79168, 3.958336, 4.7916672};

        Filter filter = new ExponentialMovingAverageFilter(0.8);
        double[] result = filter.filter(v);

        Assertions.assertArrayEquals(expected, result, 0.01);
    }
}
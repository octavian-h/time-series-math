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
package ro.hasna.ts.math.normalization;

import org.apache.commons.math3.exception.NumberIsTooLargeException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ro.hasna.ts.math.util.TimeSeriesPrecision;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class MinMaxNormalizerTest {

    @Test
    public void testConstructor() {
        Throwable exception = assertThrows(NumberIsTooLargeException.class, () -> new MinMaxNormalizer(4, 3));
        assertThat(exception.getMessage()).contains("4 is larger than the maximum (3)");
    }

    @Test
    public void testNormalizeDefaultConstructor() {
        MinMaxNormalizer normalizer = new MinMaxNormalizer();
        double[] v = {1.0, 2.0, 3.0, 4.0, 5.0};
        double[] expected = {0.0, 0.25, 0.5, 0.75, 1.0};

        double[] out = normalizer.normalize(v);

        Assertions.assertArrayEquals(expected, out, TimeSeriesPrecision.EPSILON);
    }

    @Test
    public void testNormalize() {
        MinMaxNormalizer normalizer = new MinMaxNormalizer(-1, 1);
        double[] v = {1.0, 2.0, 3.0, 4.0, 5.0};
        double[] expected = {-1.0, -0.5, 0.0, 0.5, 1.0};

        double[] out = normalizer.normalize(v);

        Assertions.assertArrayEquals(expected, out, TimeSeriesPrecision.EPSILON);
    }

    @Test
    public void testNormalizeConstantSeries() {
        double[] out = new MinMaxNormalizer(-1, 1).normalize(new double[]{3, 3});

        Assertions.assertArrayEquals(new double[]{-1, -1}, out, 0);
    }
}
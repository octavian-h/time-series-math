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
package ro.hasna.ts.math.exception;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ro.hasna.ts.math.representation.PiecewiseLinearAggregateApproximation;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class NumberIsNotDivisibleExceptionTest {

    @Test
    public void testGetFactor() {
        PiecewiseLinearAggregateApproximation paa = new PiecewiseLinearAggregateApproximation(4);
        double[] v = {1, 2, 3, 4, 5};

        NumberIsNotDivisibleException e = assertThrows(NumberIsNotDivisibleException.class, () -> paa.transform(v));
        Assertions.assertEquals(5, e.getArgument().intValue());
        Assertions.assertEquals(4, e.getFactor().intValue());
        Assertions.assertEquals("5 is not divisible with 4", e.getMessage());
    }
}
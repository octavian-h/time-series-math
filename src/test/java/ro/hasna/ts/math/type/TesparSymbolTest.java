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
package ro.hasna.ts.math.type;

import org.hipparchus.exception.MathIllegalArgumentException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ro.hasna.ts.math.util.TimeSeriesPrecision;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class TesparSymbolTest {

    @Test
    public void testConstructorException() {
        Throwable exception = assertThrows(MathIllegalArgumentException.class, () -> new TesparSymbol(10, 3, -5.5));
        assertThat(exception.getMessage()).contains("-5.5 is smaller than the minimum (0)");
    }

    @Test
    public void testGetters() {
        TesparSymbol symbol = new TesparSymbol(10, 3, 5.5);

        Assertions.assertEquals(10, symbol.getDuration());
        Assertions.assertEquals(3, symbol.getShape());
        Assertions.assertEquals(5.5, symbol.getAmplitude(), TimeSeriesPrecision.EPSILON);
    }
}
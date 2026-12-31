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

import org.hipparchus.exception.DummyLocalizable;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ArrayLengthIsTooSmallExceptionTest {
    @Test
    public void preservesCustomContextAndExcludedBound() {
        ArrayLengthIsTooSmallException exception = new ArrayLengthIsTooSmallException(
                new DummyLocalizable("length {0} must exceed {1}"), 2, 3, false);

        assertThat(exception.getMessage()).isEqualTo("length 2 must exceed 3");
        assertThat(exception.getArgument()).isEqualTo(2);
        assertThat(exception.getMin()).isEqualTo(3);
        assertThat(exception.getBoundIsAllowed()).isFalse();
    }
}

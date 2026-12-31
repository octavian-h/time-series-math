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

import org.hipparchus.transform.FastCosineTransformer;
import org.hipparchus.transform.TransformType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;


@MockitoSettings(strictness = Strictness.WARN)
@ExtendWith(MockitoExtension.class)
public class DiscreteCosineTransformTest {

    @InjectMocks
    private DiscreteCosineTransform discreteCosineTransform;

    @Mock
    private FastCosineTransformer fastCosineTransformer;

    @BeforeEach
    public void setUp() {
        Mockito.when(fastCosineTransformer.transform(Mockito.any(), Mockito.any())).thenReturn(new double[]{0});
    }

    @AfterEach
    public void tearDown() {
        discreteCosineTransform = null;
        fastCosineTransformer = null;
    }

    @Test
    public void testTransform() {
        double[] v = {1, 2, 3, 4, 5, 6};
        discreteCosineTransform.transform(v);

        Mockito.verify(fastCosineTransformer).transform(new double[]{1, 2, 3, 4, 5, 6, 0, 0, 0}, TransformType.FORWARD);
    }

    @Test
    public void testTransformPowerOfTwoPlusOne() {
        double[] v = {1, 2, 3, 4, 5, 6, 7, 8, 9};
        discreteCosineTransform.transform(v);

        Mockito.verify(fastCosineTransformer).transform(v, TransformType.FORWARD);
    }

    @Test
    public void testTransformRealCoefficients() {
        double[] result = new DiscreteCosineTransform().transform(new double[]{1, 2, 3, 4, 5});

        Assertions.assertArrayEquals(new double[]{12, -2 - Math.sqrt(2), 0}, result, 1e-12);
    }
}
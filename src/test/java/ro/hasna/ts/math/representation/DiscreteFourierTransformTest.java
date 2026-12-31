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

import org.hipparchus.complex.Complex;
import org.hipparchus.transform.DftNormalization;
import org.hipparchus.transform.FastFourierTransformer;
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
import ro.hasna.ts.math.util.TimeSeriesPrecision;

@MockitoSettings(strictness = Strictness.WARN)
@ExtendWith(MockitoExtension.class)
public class DiscreteFourierTransformTest {

    @InjectMocks
    private DiscreteFourierTransform discreteFourierTransform;

    @Mock
    private FastFourierTransformer fastFourierTransformer;

    @BeforeEach
    public void setUp() {
        Mockito.when(fastFourierTransformer.transform(Mockito.<double[]>any(), Mockito.any())).thenReturn(new Complex[]{new Complex(0)});
    }

    @AfterEach
    public void tearDown() {
        discreteFourierTransform = null;
        fastFourierTransformer = null;
    }

    @Test
    public void testTransform() {
        double[] v = {1, 2, 3};
        discreteFourierTransform.transform(v);

        Mockito.verify(fastFourierTransformer).transform(new double[]{1, 2, 3, 0}, TransformType.FORWARD);
    }

    @Test
    public void testTransformPowerOfTwo() {
        double[] v = {1, 2, 3, 4};
        discreteFourierTransform.transform(v);

        Mockito.verify(fastFourierTransformer).transform(v, TransformType.FORWARD);
    }

    @Test
    public void testTransformRealCoefficients() {
        double[] result = new DiscreteFourierTransform().transform(new double[]{1, 2, 3, 4});

        Assertions.assertArrayEquals(new double[]{2.5, Math.sqrt(2), 1}, result, 1e-12);
    }

    @Test
    public void reverseTransform() {
        double[] v = {1, 2, 2, 5, 50, 25, 18, 0};
        double[] v2 = {4, 3, 2, 1, 0, 0, 0, 0};
        FastFourierTransformer fft = new FastFourierTransformer(DftNormalization.STANDARD);
        Complex[] transformB = fft.transform(v, TransformType.FORWARD);
        Complex[] transformA = fft.transform(v2, TransformType.FORWARD);
        for (int i = 0; i < 8; i++) {
            transformA[i] = transformA[i].multiply(transformB[i]);
        }
        Complex[] reverse = fft.transform(transformA, TransformType.INVERSE);
        double[] expected = {65, 29, 16, 31, 221, 262, 252, 154};
        Assertions.assertEquals(expected.length, reverse.length);
        for (int i = 0; i < expected.length; i++) {
            Assertions.assertEquals(expected[i], reverse[i].getReal(), TimeSeriesPrecision.EPSILON);
            Assertions.assertEquals(0, reverse[i].getImaginary(), TimeSeriesPrecision.EPSILON);
        }
    }

    @Test
    public void testTransformSineWave() {
        double signalFrequency = 100;
        double amplitude = 30;
        double displacement = 17;
        double samplingFrequency = signalFrequency * 8; //it should be at least double (Shannon Theorem)
        int len = 1000;
        double[] v = new double[len];
        for (int i = 0; i < len; i++) {
            v[i] = amplitude * Math.sin(2 * Math.PI * signalFrequency * i / samplingFrequency) + displacement;
        }

        double[] result = new DiscreteFourierTransform().transform(v);

        double max = 0;
        int pos = 0;
        for (int i = 1; i < result.length; i++) {
            if (max < result[i]) {
                max = result[i];
                pos = i;
            }
        }

        int powerOfTwo = Integer.highestOneBit(len);
        if (len != powerOfTwo) {
            powerOfTwo = powerOfTwo << 1;
        }

        Assertions.assertEquals(amplitude, max, TimeSeriesPrecision.EPSILON);
        Assertions.assertEquals(signalFrequency, pos * samplingFrequency / powerOfTwo, TimeSeriesPrecision.EPSILON);
        Assertions.assertEquals(displacement, result[0], TimeSeriesPrecision.EPSILON);
    }
}

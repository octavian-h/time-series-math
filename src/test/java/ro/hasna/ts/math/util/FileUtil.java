/*
 * Copyright 2026 Octavian Hasna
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
package ro.hasna.ts.math.util;

import java.io.InputStream;
import java.util.Objects;

/**
 * Gives access to the data files used by the unit tests.
 */
public final class FileUtil {

    private FileUtil() {
    }

    public static InputStream data100k() {
        return open("/data-100k.txt");
    }

    public static InputStream data1m() {
        return open("/data-1m.txt");
    }

    public static InputStream query128() {
        return open("/query-128.txt");
    }

    private static InputStream open(String name) {
        return Objects.requireNonNull(FileUtil.class.getResourceAsStream(name), "Missing test resource " + name);
    }
}

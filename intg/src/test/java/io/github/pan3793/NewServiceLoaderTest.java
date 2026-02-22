/**
 * Copyright (C) 2026 Cheng Pan (pan3793@gmail.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.pan3793;

import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;

public class NewServiceLoaderTest {

    @Test
    void newLoad() {
        Iterator<Token> iterator = ServiceLoader.load(Token.class).iterator();
        while (true) {
            try {
                if (!iterator.hasNext()) {
                    break;
                }
                Token impl = iterator.next();
                System.out.println("load a Token implementation: " + impl.value());
            } catch (ServiceConfigurationError | LinkageError e) {
                System.err.println("Failed to load a Token implementation, due to:");
                System.err.println(e.getClass().getName() + ": " + e.getMessage());
            }
        }
    }
}

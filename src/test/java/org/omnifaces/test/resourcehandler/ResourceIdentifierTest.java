/*
 * Copyright OmniFaces
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 */
package org.omnifaces.test.resourcehandler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.omnifaces.resourcehandler.ResourceIdentifier;

class ResourceIdentifierTest {

    @ParameterizedTest
    @ValueSource(strings = { "site.css?version=1#theme", "site.css#theme?version=1", "site.css;version=1?x#theme" })
    void suffixes_do_not_affect_resource_identity(String name) {
        assertEquals(new ResourceIdentifier("css", "site.css"), new ResourceIdentifier("css", name));
    }

    @Test
    void preserves_literal_and_encoded_names() {
        assertEquals("*", new ResourceIdentifier("css", "*").getName());
        assertEquals("file%3F%23%3B.js", new ResourceIdentifier("js:file%3F%23%3B.js").getName());
    }

    @Test
    void distinguishes_empty_and_absent_names() {
        assertEquals("", new ResourceIdentifier("css", "?version=1").getName());
        assertNull(new ResourceIdentifier("css", null).getName());
    }
}

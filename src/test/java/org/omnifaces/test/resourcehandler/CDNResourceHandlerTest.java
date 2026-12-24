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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.omnifaces.resourcehandler.CDNResourceHandler.PARAM_NAME_CDN_DISABLED;
import static org.omnifaces.resourcehandler.CDNResourceHandler.PARAM_NAME_CDN_RESOURCES;

import jakarta.faces.application.Application;
import jakarta.faces.application.ApplicationWrapper;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.ExternalContextWrapper;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.FacesContextWrapper;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.omnifaces.resourcehandler.CDNResourceHandler;
import org.omnifaces.resourcehandler.RemappedResource;

class CDNResourceHandlerTest {

    private final TestFacesContext context = new TestFacesContext();
    private final RemappedResource original = new RemappedResource("local.js", null, "/local.js");
    private CDNResourceHandler handler;

    @BeforeEach
    void setUp() {
        context.install();
        handler = new CDNResourceHandler(null);
    }

    @AfterEach
    void tearDown() {
        context.uninstall();
    }

    @Test
    void skips_expressions_for_unmapped_resources_and_libraries() {
        assertSame(original, handler.decorateResource(original, "card.xhtml", "components"));
        assertSame(original, handler.decorateResource(original, "local.js", null));
        assertEquals(0, context.evaluations);
    }

    @Test
    void exact_matches_take_precedence_and_stay_scoped_to_the_library() {
        assertEquals("/public/app.js", handler.decorateResource(original, "app.js?v=1", null).getRequestPath());
        assertEquals("/special/app.js", handler.decorateResource(original, "app.js;v=1", "js").getRequestPath());
        assertEquals("/assets/other.js?v=1", handler.decorateResource(original, "other.js?v=1", "js").getRequestPath());
    }

    @Test
    void evaluates_the_disabled_condition_for_each_match() {
        context.disabled = true;
        assertSame(original, handler.decorateResource(original, "app.js", null));
        assertSame(original, handler.decorateResource(original, "other.js", "js"));
        context.disabled = false;
        assertEquals("/assets/other.js", handler.decorateResource(original, "other.js", "js").getRequestPath());
    }

    private static class TestFacesContext extends FacesContextWrapper {

        private boolean disabled;
        private int evaluations;

        private TestFacesContext() {
            super(null);
        }

        void install() {
            setCurrentInstance(this);
        }

        void uninstall() {
            setCurrentInstance(null);
        }

        @Override
        public ExternalContext getExternalContext() {
            return new ExternalContextWrapper(null) {
                @Override
                public String getInitParameter(String name) {
                    if (PARAM_NAME_CDN_RESOURCES.equals(name)) {
                        return "app.js=/public/app.js, js:app.js=/special/app.js, js:*=/assets/*";
                    }
                    return PARAM_NAME_CDN_DISABLED.equals(name) ? "#{disabled}" : null;
                }
            };
        }

        @Override
        public Application getApplication() {
            return new ApplicationWrapper(null) {
                @Override
                public <T> T evaluateExpressionGet(FacesContext context, String expression, Class<? extends T> expectedType) {
                    evaluations++;
                    return expectedType.cast("#{disabled}".equals(expression) ? disabled : expression);
                }
            };
        }
    }

}

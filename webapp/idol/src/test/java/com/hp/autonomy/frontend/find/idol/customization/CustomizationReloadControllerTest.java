/*
 * Copyright 2017 Open Text.
 *
 * Licensed under the MIT License (the "License"); you may not use this file
 * except in compliance with the License.
 *
 * The only warranties for products and services of Open Text and its affiliates
 * and licensors ("Open Text") are as may be set forth in the express warranty
 * statements accompanying such products and services. Nothing herein should be
 * construed as constituting an additional warranty. Open Text shall not be
 * liable for technical or editorial errors or omissions contained herein. The
 * information contained herein is subject to change without notice.
 */

package com.hp.autonomy.frontend.find.idol.customization;

import com.hp.autonomy.frontend.find.core.customization.ReloadableCustomizationComponent;
import com.hp.autonomy.frontend.find.core.customization.style.CssGenerationException;
import com.hp.autonomy.frontend.find.core.web.ControllerUtils;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Collection;

import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CustomizationReloadControllerTest {
    private CustomizationReloadController controller;
    @Mock
    private ControllerUtils controllerUtils;
    @Mock
    private ReloadableCustomizationComponent reloadable1;
    @Mock
    private ReloadableCustomizationComponent reloadable2;
    @Mock
    private HttpServletResponse response;

    @Before
    public void setUp() throws Exception {
        doNothing().when(reloadable1).reload();
        doNothing().when(reloadable2).reload();
        Collection<ReloadableCustomizationComponent> reloadableCustomizationComponents = new ArrayList<>();
        reloadableCustomizationComponents.add(reloadable1);
        reloadableCustomizationComponents.add(reloadable2);
        controller = new CustomizationReloadController("/", reloadableCustomizationComponents, controllerUtils, response);
    }

    @Test
    public void testReloadConfig() throws Exception {
        final ResponseEntity<Void> res = controller.reloadCustomizationConfig();
        verify(reloadable1, times(1)).reload();
        verify(reloadable2, times(1)).reload();
        assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
    }

    @Test
    public void testReloadConfigHandlesExceptions() throws Exception {
        doThrow(new CssGenerationException("ouch!")).when(reloadable1).reload();
        try {
            controller.reloadCustomizationConfig();
            fail("Expected exception to have been thrown");
        } catch(final IllegalStateException e) {
            assertThat("Propagated exception has the correct message",
                       e.getMessage(),
                       containsString("ouch!"));
        }
    }
}

/*
 * Copyright 2015 Open Text.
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

package com.hp.autonomy.frontend.find.idol.configuration;

import com.hp.autonomy.frontend.configuration.BaseConfigFileService;
import com.hp.autonomy.frontend.configuration.aci.CommunityService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RunWith(MockitoJUnitRunner.class)
public class IdolConfigurationControllerTest {
    @Mock private CommunityService communityService;
    @Mock private BaseConfigFileService<IdolFindConfig> configService;
    @Mock private IdolFindConfig config;
    private IdolConfigurationController controller;

    @Before
    public void setUp() {
        controller = new IdolConfigurationController(communityService, configService);
    }

    @Test
    public void testReloadConfig() throws Exception {
        final ResponseEntity<Void> res = controller.reloadConfig();
        Assert.assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
        Mockito.verify(configService).init();
        Mockito.verifyNoMoreInteractions(configService);
    }

}

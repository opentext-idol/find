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

package com.hp.autonomy.frontend.find.idol.profile;

import com.hp.autonomy.frontend.configuration.ConfigFileService;
import com.hp.autonomy.frontend.configuration.authentication.CommunityPrincipal;
import com.hp.autonomy.frontend.find.core.configuration.ProfileOptions;
import com.hp.autonomy.frontend.find.core.configuration.UiCustomization;
import com.hp.autonomy.frontend.find.idol.configuration.IdolFindConfig;
import com.hp.autonomy.user.UserService;
import com.hpe.bigdata.frontend.spring.authentication.AuthenticationInformationRetriever;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Set;

@RunWith(MockitoJUnitRunner.class)
public class ProfileControllerTest {
    @Mock private UserService userService;
    @Mock private AuthenticationInformationRetriever<?, CommunityPrincipal> authenticationInformationRetriever;
    @Mock private ConfigFileService<IdolFindConfig> configService;
    @Mock private IdolFindConfig config;
    private ProfileController controller;

    @Before
    public void setUp() {
        Mockito.doReturn(new CommunityPrincipal(123, "the user", "sec-info", Set.of(), Map.of()))
                .when(authenticationInformationRetriever).getPrincipal();
        Mockito.doReturn(config).when(configService).getConfig();
        controller = new ProfileController(userService, authenticationInformationRetriever, configService);
    }

    @Test
    public void testUpdateProfileViewDocument_enabled() throws Exception {
        mockConfig(true);
        final ResponseEntity<Void> res = controller.updateProfileViewDocument("test-ref");
        Assert.assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
        Mockito.verify(userService).profileUser("the user", "test-ref");
    }

    @Test
    public void testUpdateProfileViewDocument_disabled() throws Exception {
        mockConfig(false);
        final ResponseEntity<Void> res = controller.updateProfileViewDocument("test-ref");
        Assert.assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
        Mockito.verifyNoInteractions(userService);
    }

    private void mockConfig(final boolean updateProfileOnView) {
        final UiCustomization uiCustomization = Mockito.mock(UiCustomization.class);
        Mockito.doReturn(uiCustomization).when(config).getUiCustomization();
        final ProfileOptions profile = Mockito.mock(ProfileOptions.class);
        Mockito.doReturn(profile).when(uiCustomization).getProfile();
        Mockito.doReturn(updateProfileOnView).when(profile).getUpdateProfileOnView();
    }

}

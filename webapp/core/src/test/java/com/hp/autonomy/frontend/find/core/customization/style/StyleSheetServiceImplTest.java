/*
 * Copyright 2026 Open Text.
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

package com.hp.autonomy.frontend.find.core.customization.style;

import com.hp.autonomy.frontend.configuration.ConfigService;
import com.hp.autonomy.frontend.find.core.configuration.style.StyleConfiguration;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Map;
import java.util.Optional;

/**
 * Compiles the real stylesheets against the real classpath - picks up resources that core should package.
 */
@RunWith(MockitoJUnitRunner.class)
public class StyleSheetServiceImplTest {
    // Unique values very unlikely to show up in the stylesheet by default
    private static final String TERM_HIGHLIGHT_COLOR = "#123456";
    private static final String TERM_HIGHLIGHT_BACKGROUND = "#654321";

    // An existing LESS variable (navigation.less height) overridable via the "variables" config
    private static final String DEFAULT_NAV_BAR_HEIGHT = "50px";
    private static final String NAV_BAR_HEIGHT = "123px";

    // Matches the shipped default style configuration, where no highlight colour is applied
    private static final String DEFAULT_TERM_HIGHLIGHT_COLOR = "''";
    private static final String DEFAULT_TERM_HIGHLIGHT_BACKGROUND = "''";

    @Mock private ConfigService<StyleConfiguration> configService;

    @Test
    public void testApp_defaults() throws Exception {
        final StyleSheetServiceImpl styleSheetService = createStyleSheetService(DEFAULT_TERM_HIGHLIGHT_COLOR, DEFAULT_TERM_HIGHLIGHT_BACKGROUND);

        final String css = assertCompiled(styleSheetService, "app.css");
        Assert.assertFalse("color", css.contains("color:" + TERM_HIGHLIGHT_COLOR));
        Assert.assertFalse("background", css.contains("background:" + TERM_HIGHLIGHT_BACKGROUND));
        Assert.assertTrue("height", css.contains("height:" + DEFAULT_NAV_BAR_HEIGHT));
    }

    @Test
    public void testLogin_defaults() throws Exception {
        final StyleSheetServiceImpl styleSheetService = createStyleSheetService(DEFAULT_TERM_HIGHLIGHT_COLOR, DEFAULT_TERM_HIGHLIGHT_BACKGROUND);

        assertCompiled(styleSheetService, "login.css");
    }

    @Test
    public void testApp_customHighlight() throws Exception {
        final StyleSheetServiceImpl styleSheetService = createStyleSheetService(TERM_HIGHLIGHT_COLOR, TERM_HIGHLIGHT_BACKGROUND);

        final String css = assertCompiled(styleSheetService, "app.css");
        Assert.assertTrue("color", css.contains("color:" + TERM_HIGHLIGHT_COLOR));
        Assert.assertTrue("background", css.contains("background:" + TERM_HIGHLIGHT_BACKGROUND));
    }

    @Test
    public void testLogin_customHighlight() throws Exception {
        final StyleSheetServiceImpl styleSheetService = createStyleSheetService(TERM_HIGHLIGHT_COLOR, TERM_HIGHLIGHT_BACKGROUND);

        final String css = assertCompiled(styleSheetService, "login.css");
        Assert.assertFalse("color", css.contains("color:" + TERM_HIGHLIGHT_COLOR));
        Assert.assertFalse("background", css.contains("background:" + TERM_HIGHLIGHT_BACKGROUND));
    }

    @Test
    public void testApp_customVariable() throws Exception {
        final StyleConfiguration configuration = StyleConfiguration.builder()
            .termHighlightColor(DEFAULT_TERM_HIGHLIGHT_COLOR)
            .termHighlightBackground(DEFAULT_TERM_HIGHLIGHT_BACKGROUND)
            .variables(Map.of("navBarHeight", NAV_BAR_HEIGHT))
            .build();

        final StyleSheetServiceImpl styleSheetService = createStyleSheetService(configuration);

        final String css = assertCompiled(styleSheetService, "app.css");
        Assert.assertTrue("height", css.contains("height:" + NAV_BAR_HEIGHT));
    }

    @Test
    public void testVariables_nameConflict() {
        final StyleConfiguration configuration = StyleConfiguration.builder()
            .termHighlightColor(DEFAULT_TERM_HIGHLIGHT_COLOR)
            .termHighlightBackground(DEFAULT_TERM_HIGHLIGHT_BACKGROUND)
            .variables(Map.of("termHighlightColor", "#abcdef"))
            .build();

        Assert.assertThrows(CssGenerationException.class, () -> createStyleSheetService(configuration));
    }

    private StyleSheetServiceImpl createStyleSheetService(final String termHighlightColor, final String termHighlightBackground) throws CssGenerationException {
        final StyleConfiguration configuration = StyleConfiguration.builder()
            .termHighlightColor(termHighlightColor)
            .termHighlightBackground(termHighlightBackground)
            .build();

        return createStyleSheetService(configuration);
    }

    private StyleSheetServiceImpl createStyleSheetService(final StyleConfiguration configuration) throws CssGenerationException {
        Mockito.doReturn(configuration).when(configService).getConfig();

        final StyleSheetServiceImpl styleSheetService = new StyleSheetServiceImpl(configService, "HEAD");
        styleSheetService.generateCss();

        return styleSheetService;
    }

    private String assertCompiled(final StyleSheetServiceImpl styleSheetService, final String fileName) {
        final Optional<StyleSheet> styleSheet = styleSheetService.getCss(fileName);
        Assert.assertTrue("present", styleSheet.isPresent());
        final String css = styleSheet.get().getStyleSheet();
        Assert.assertFalse("blank", css.isBlank());
        return css;
    }
}

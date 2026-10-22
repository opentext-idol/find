/*
 * Copyright 2016-2017 Open Text.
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

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AssetType {
    BIG_LOGO("big-logo", "/static/img/logo_splash.png"),
    SMALL_LOGO("small-logo", "/static/img/logo_header.png"),
    SPLASH_FOOTER_LOGO("splash-footer-logo", "/static/img/logo_splash_footer.png"),
    LOGIN_LOGO("login-logo", "/static/img/logo_login.png");

    private final String directory;
    private final String defaultValue;
}

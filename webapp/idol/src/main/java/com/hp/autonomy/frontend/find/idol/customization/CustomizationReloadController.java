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

import com.hp.autonomy.frontend.find.core.beanconfiguration.AppConfiguration;
import com.hp.autonomy.frontend.find.core.customization.ReloadableCustomizationComponent;
import com.hp.autonomy.frontend.find.core.web.ControllerUtils;
import com.hp.autonomy.frontend.find.core.web.ErrorModelAndViewInfo;
import com.hp.autonomy.frontend.find.core.web.FindController;
import com.hp.autonomy.frontend.find.idol.api.CustomizationReloadApi;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.net.URI;
import java.util.Collection;

@Controller
@Slf4j
public class CustomizationReloadController implements CustomizationReloadApi {
    private final ControllerUtils controllerUtils;
    private final Collection<ReloadableCustomizationComponent> reloadableCustomizationComponents;
    private final String contextPath;
    private final HttpServletResponse response;

    @Autowired
    public CustomizationReloadController(
        @Value(AppConfiguration.SERVER_CONTEXT_PATH) String contextPath,
        final Collection<ReloadableCustomizationComponent> reloadableCustomizationComponents,
        final ControllerUtils controllerUtils,
        final HttpServletResponse response)
    {
        this.reloadableCustomizationComponents = reloadableCustomizationComponents;
        this.controllerUtils = controllerUtils;
        this.contextPath = contextPath;
        this.response = response;
    }

    @Override
    public ResponseEntity<Void> reloadCustomizationConfig() {
        for(final ReloadableCustomizationComponent component : reloadableCustomizationComponents) {
            log.info("Reloading customization component: " + component.getClass().getSimpleName());
            try {
                component.reload();
            } catch (final RuntimeException e) {
                throw e;
            } catch (final Exception e) {
                throw new IllegalStateException(e.getMessage(), e);
            }
        }

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView errorHandler(
        final HttpServletRequest request,
        final Exception e)
    {
        log.error("Failed to reload customization component", e);

        return controllerUtils.buildErrorModelAndView(
            new ErrorModelAndViewInfo.Builder()
                .setRequest(request)
                .setMainMessageCode(null)
                .setSubMessageCode(null)
                .setMainMessage(e.getMessage())
                .setSubMessage(e.getCause().getMessage())
                .setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .setButtonHref(URI.create(FindController.APP_PATH))
                .setAuthError(false)
                .build()
        );
    }
}

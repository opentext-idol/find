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

package com.hp.autonomy.frontend.find.idol.view;

import com.autonomy.aci.client.services.AciErrorException;
import com.hp.autonomy.frontend.find.core.view.ViewController;
import com.hp.autonomy.frontend.find.core.web.ControllerUtils;
import com.hp.autonomy.frontend.find.core.web.ErrorModelAndViewInfo;
import com.hp.autonomy.frontend.find.idol.api.ViewApi;
import com.hp.autonomy.frontend.logging.Markers;
import com.hp.autonomy.searchcomponents.core.view.ViewingPart;
import com.hp.autonomy.searchcomponents.idol.view.*;
import com.hp.autonomy.user.UserService;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@Slf4j
class IdolViewController extends ViewController<IdolViewRequest, String, AciErrorException> implements ViewApi {
    private final ControllerUtils controllerUtils;
    private final UserService userService;
    private final HttpServletResponse response;

    @SuppressWarnings("TypeMayBeWeakened")
    @Autowired
    public IdolViewController(
            final IdolViewServerService viewServerService,
            final ObjectFactory<IdolViewRequestBuilder> viewRequestBuilder,
            final ControllerUtils controllerUtils,
            final UserService userService,
            final HttpServletResponse response
    ) {
        super(viewServerService, viewRequestBuilder);
        this.controllerUtils = controllerUtils;
        this.userService = userService;
        this.response = response;
    }

    @Override
    public ResponseEntity<Resource> viewDocument(
        final String index,
        final ViewingPart part,
        final String reference,
        final String highlightExpressions,
        final String subDocRef
    ) {
        final String urlPrefix;
        if (part == ViewingPart.ORIGINAL) {
            urlPrefix = null;
        } else {
            // relative to this API call
            final StringBuilder urlPrefixBuilder = new StringBuilder("viewDocument?part=SUBDOCUMENT");
            urlPrefixBuilder.append("&index=");
            urlPrefixBuilder.append(URLEncoder.encode(index, StandardCharsets.UTF_8));
            if (highlightExpressions != null) {
                urlPrefixBuilder.append("&highlightExpressions=");
                urlPrefixBuilder.append(URLEncoder.encode(highlightExpressions, StandardCharsets.UTF_8));
            }
            urlPrefixBuilder.append("&subDocRef=");
            urlPrefix = urlPrefixBuilder.toString();
        }


        try {
            super.viewDocument(reference, index, highlightExpressions, part, urlPrefix, subDocRef, response);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }

        // tell Spring the request has already been handled
        return null;
    }

    @Override
    public ResponseEntity<Resource> viewStaticContentPromotion(final String reference) {
        try {
            super.viewStaticContentPromotion(reference, response);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }

        // tell Spring the request has already been handled
        return null;
    }

    @SuppressWarnings("TypeMayBeWeakened")
    @ExceptionHandler
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleViewDocumentNotFoundException(
            final ViewDocumentNotFoundException e,
            final HttpServletRequest request,
            final ServletResponse response
    ) {
        response.reset();

        final String reference = e.getReference();

        log.info(Markers.AUDIT, "TRIED TO VIEW NON EXISTENT DOCUMENT WITH REFERENCE {}", reference);

        return controllerUtils.buildErrorModelAndView(new ErrorModelAndViewInfo.Builder()
                .setRequest(request)
                .setMainMessageCode("error.documentNotFound")
                .setSubMessageCode("error.referenceDoesNotExist")
                .setSubMessageArguments(new Object[]{reference})
                .setStatusCode(HttpStatus.NOT_FOUND.value())
                .setContactSupport(true)
                .setException(e)
                .build());
    }

    @SuppressWarnings("TypeMayBeWeakened")
    @ExceptionHandler
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ModelAndView handleViewServerErrorException(
            final ViewServerErrorException e,
            final HttpServletRequest request,
            final ServletResponse response
    ) {
        response.reset();

        final String reference = e.getReference();

        log.info(Markers.AUDIT, "TRIED TO VIEW DOCUMENT WITH REFERENCE {} BUT VIEW SERVER RETURNED AN ERROR PAGE", reference);

        return controllerUtils.buildErrorModelAndView(new ErrorModelAndViewInfo.Builder()
                .setRequest(request)
                .setMainMessageCode("error.viewServerErrorMain")
                .setSubMessageCode("error.viewServerErrorSub")
                .setSubMessageArguments(new Object[]{reference})
                .setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .setContactSupport(true)
                .setException(e)
                .build());
    }
}

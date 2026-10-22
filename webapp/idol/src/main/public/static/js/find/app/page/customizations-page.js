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

const _ = require('underscore');
const $ = require('jquery');
const BasePage = require('js-whatever/js/base-page');
const AssetWidget = require('find/app/page/customizations/asset-widget');
const i18n = require('find/nls/bundle');
const template = require('find/templates/app/page/customizations-page.html');

// matches the AssetType enum on the server
const ASSET_TYPES = {
    bigLogo: {
        defaultImage: '/img/logo_splash.png',
        height: 45,
        type: 'BIG_LOGO',
        width: 135
    },
    smallLogo: {
        defaultImage: '/img/logo_header.png',
        height: 22,
        type: 'SMALL_LOGO',
        width: 144
    },
    splashFooterLogo: {
        defaultImage: '/img/logo_splash_footer.png',
        height: 55,
        type: 'SPLASH_FOOTER_LOGO',
        width: 229
    },
    loginLogo: {
        defaultImage: '/img/logo_login.png',
        height: 55,
        type: 'LOGIN_LOGO',
        width: 229
    }
};

module.exports = BasePage.extend({
        template: _.template(template),

        className: 'container-fluid',

        initialize: function(options) {
            this.assets = [
                [
                    _.extend({
                        collection: options.bigLogoCollection,
                        description: i18n['customizations.bigLogo.description'],
                        imageClass: 'big-logo-background',
                        title: i18n['customizations.bigLogo'],
                    }, ASSET_TYPES.bigLogo),
                    _.extend({
                        collection: options.smallLogoCollection,
                        description: i18n['customizations.smallLogo.description'],
                        imageClass: 'small-logo-background',
                        title: i18n['customizations.smallLogo'],
                    }, ASSET_TYPES.smallLogo),
                    _.extend({
                        collection: options.splashFooterLogoCollection,
                        description: i18n['customizations.splashFooterLogo.description'],
                        imageClass: 'splash-footer-logo-background',
                        title: i18n['customizations.splashFooterLogo'],
                    }, ASSET_TYPES.splashFooterLogo),
                    _.extend({
                        collection: options.loginLogoCollection,
                        description: i18n['customizations.loginLogo.description'],
                        imageClass: 'login-logo-background',
                        title: i18n['customizations.loginLogo'],
                    }, ASSET_TYPES.loginLogo)
                ]
            ];

            this.assetWidgets = _.map(this.assets, function(group) {
                return _.map(group, function(asset) {
                    return new AssetWidget(asset);
                })
            })
        },

        render: function() {
            this.$el.html(this.template({
                i18n: i18n
            }));

            this.$widgets = this.$('.widgets');

            _.each(this.assetWidgets, function(widgetGroup) {
                var $groupEl = $('<div class="row"></div>');

                _.each(widgetGroup, function(widget) {
                    widget.render();

                    $groupEl.append(widget.$el);
                });

                this.$widgets.append($groupEl);
            }, this)
        }

    }, {
        AssetTypes: ASSET_TYPES
    });


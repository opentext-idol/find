/*
 * Copyright 2016 Open Text.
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
const CommunityWidget = require('settings/js/widgets/community-widget');
const SecurityTypesModel = require('settings/js/models/security-types-model');
const widgetTemplate = require('find/templates/app/page/settings/widget.html');
const serverTemplate = require('find/templates/app/page/settings/server-widget.html');
const aciTemplate = require('find/templates/app/page/settings/aci-widget.html');

module.exports = CommunityWidget.extend({
    className: 'panel-group',
    controlGroupClass: 'form-group',
    formControlClass: 'form-control',
    errorClass: 'has-error',
    successClass: 'has-success',

    aciTemplate: _.template(aciTemplate),
    serverTemplate: _.template(serverTemplate),
    widgetTemplate: _.template(widgetTemplate)
});

module.exports.Model = SecurityTypesModel.extend({

    fetch: function(options) {
        return SecurityTypesModel.prototype.fetch.call(this, _.extend({
            method: 'POST'
        }, options));
    }

});

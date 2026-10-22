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
const QueryManipulationWidget = require('settings/js/widgets/query-manipulation-widget');
const EnableView = require('find/app/page/settings/enable-view');
const extensionsTemplate = require('find/templates/app/page/settings/query-manipulation-widget-extensions.html');
const widgetTemplate = require('find/templates/app/page/settings/widget.html');
const serverTemplate = require('find/templates/app/page/settings/server-widget.html');
const aciTemplate = require('find/templates/app/page/settings/aci-widget.html');

module.exports = QueryManipulationWidget.extend({
        className: 'panel-group',
        controlGroupClass: 'form-group',
        formControlClass: 'form-control',
        errorClass: 'has-error',
        successClass: 'has-success',

        aciTemplate: _.template(aciTemplate),
        serverTemplate: _.template(serverTemplate),
        widgetTemplate: _.template(widgetTemplate),

        extensionsTemplate: _.template(extensionsTemplate),

        initialize: function() {
            QueryManipulationWidget.prototype.initialize.apply(this, arguments);

            this.enableView = new EnableView({
                enableIcon: 'fa fa-file',
                strings: this.strings
            })
        },

        render: function() {
            QueryManipulationWidget.prototype.render.apply(this);

            this.enableView.render();
            const $validateButtonParent = this.$('button[name=validate]').parent();
            $validateButtonParent.before(this.enableView.el);

            $validateButtonParent.before(this.extensionsTemplate({
                strings: this.strings
            }));

            this.$blacklist = this.$('.blacklist-input');
            this.$expandQuery = this.$('.expand-query-input');
            this.$synonymDatabaseMatch = this.$('.synonym-database-match-input');
            this.$explicitProfiling = this.$('.explicit-profiling-input');

            this.listenTo(this.enableView, 'change', function() {
                this.$('.settings-required-flag').toggleClass('hide', !this.enableView.getConfig());
            })
        },

        getConfig: function() {
            return _.extend({
                blacklist: this.$blacklist.val(),
                expandQuery: this.$expandQuery.prop('checked'),
                synonymDatabaseMatch: this.$synonymDatabaseMatch.prop('checked'),
                explicitProfiling: this.$explicitProfiling.prop('checked'),
                enabled: this.enableView.getConfig()
            }, QueryManipulationWidget.prototype.getConfig.call(this))
        },

        updateConfig: function(config) {
            QueryManipulationWidget.prototype.updateConfig.call(this, config);

            this.enableView.updateConfig(config.enabled);

            this.$blacklist.val(config.blacklist);
            this.$expandQuery.prop('checked', config.expandQuery);
            this.$synonymDatabaseMatch.prop('checked', config.synonymDatabaseMatch !== false);
            this.$explicitProfiling.prop('checked', config.explicitProfiling !== false);
        },

        shouldValidate: function() {
            return this.enableView.getConfig();
        }
    });


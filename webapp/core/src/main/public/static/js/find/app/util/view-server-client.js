const $ = require('jquery');
const _ = require('underscore');
const databaseNameResolver = require('find/app/util/database-name-resolver');

module.exports = {
        /**
         * Update the current user's profile to record viewing a document in a text index, and get the view document URL
         * for the document.
         *
         * @param {String} model
         * @param {Boolean} highlightExpressions
         * @param {Boolean} original Whether to retrieve the original file (skip conversion to HTML)
         * @return {String}
         */
        getHref: function(model, highlightExpressions, original) {
            const reference = model.get('reference');

            // update profile
            const queryString = $.param({ reference });
            $.ajax('/api/public/profile/viewDocument?' + queryString, {
                method: 'POST',
                error: function (xhr, status, message) {
                    console.error('Error updating profile on view document: ' + status + ' ' + message);
                }
            });

            const commonParams = {
                index: databaseNameResolver.resolveDatabaseNameForDocumentModel(model),
                highlightExpressions: highlightExpressions || null
            };

            return 'api/public/view/viewDocument?' + $.param(_.defaults({
                reference,
                part: original ? 'ORIGINAL' : 'DOCUMENT',
                // relative to DOCUMENT API call
                urlPrefix: 'viewDocument?' + $.param(_.defaults({
                    part: 'SUBDOCUMENT'
                }, commonParams))
            }, commonParams), true);
        },

        /**
         * Get the view document URL for a search result triggered by a static content promotion
         * @param {String} reference Reference of the search result
         * @return {String}
         */
        getStaticContentPromotionHref: function(reference) {
            return 'api/public/view/viewStaticContentPromotion?' + $.param({
                    reference: reference
                });
        }
    };


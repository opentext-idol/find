# IDOL field usage

Find uses IDOL fields for document titles, summaries, HTML viewing, and media player.

As covered in the [Find Administration Guide](https://www.microfocus.com/documentation/idol/), Find field configuration
is found in the `fieldsInfo` section of `config.json`. This is a map of an ID to a list of IDOL field names and an
optional type. The type can be `STRING` (the default), `NUMBER`, `DATE`, `BOOLEAN`, or `RECORD`). `fieldsInfo`
controls which fields Find reads, and how and where to display fields and field values.

Some field IDs have special meaning (where multiple values for a field are supported, the type is followed by square
brackets):

| ID            | Type | Notes                                                 | Default Names            |
| ------------- | ---- | ----------------------------------------------------- | ------------------------ |
| `contentType` | `STRING` | If the value of the `content_type` field is **audio** or **video**, Find treats the document as an audio or video file, and uses the information in the `url` and `offset` fields to process the document. | `AU_REPOSITORY_METADATA_TYPE_STRING`, `REPOSITORY_METADATA_TYPE_STRING` |
| `url` | `STRING` | The URL of an audio or video file (for example, http://example.com/example_video.mp4). Find needs to be able to access this URL from the browser by using an HTTP GET request. | `AU_REPOSITORY_METADATA_URL_FILE_STRING`, `REPOSITORY_METADATA_URL_FILE_STRING` |
| `offset` | `STRING` | The time offset from the start (in seconds) at which to begin playing an audio or video file. | `OFFSET` |
| `authors` | `STRING[]` | The author of the document. Where available, Find displays the content of the IDOL `author` field in the document metadata when you view the document. | `AU_DOCUMENT_METADATA_AUTHOR_STRING`, `DOCUMENT_METADATA_AUTHOR_STRING` |
| `categories` | `STRING` | You can configure a field in your IDOL document that describes the category that the document belongs to. Where available, Find displays the content of the IDOL `category` field in the document metadata when you view the document. | `AU_REPOSITORY_METADATA_CATEGORY_STRING`, `REPOSITORY_METADATA_CATEGORY_STRING` |
| `dateCreated` | `DATE` | You can configure a field in your IDOL document that contains the date when the document was created. Where available, Find displays the content of the IDOL `date_created` or `created_date` field in the document metadata when you view the document. | `AU_DOCUMENT_METADATA_DATE_CREATED_EPOCHSECONDS`, `DOCUMENT_METADATA_DATE_CREATED_EPOCHSECONDS` |
| `dateModified` | `DATE` | You can configure a field in your IDOL document that contains the date when the document was modified. Where available, Find displays the content of the IDOL `date_modified` or `modified_date` field in the document metadata when you view the document. | `AU_DOCUMENT_METADATA_DATE_MODIFIED_EPOCHSECONDS`, `DOCUMENT_METADATA_DATE_MODIFIED_EPOCHSECONDS` |
| `latitude` | `NUMBER` | The latitude in degrees. Used to locate a document in the document detail view. | `NODE_PLACE/LAT`, `LAT` |
| `longitude` | `NUMBER` | The longitude in degrees. Used to locate a document in the document detail view. | `NODE_PLACE/LON`, `LON` |
| `mmapEventSourceType` | `STRING` | The type of the MMAP event source - `Camera` or `Channel`. Required for opening a document in MMAP. | `MMAP_EVENT_SOURCE_TYPE` |
| `mmapEventSourceName` | `STRING` | The name of the MMAP camera or channel containing the event. Required for opening a document in MMAP. | `MMAP_EVENT_SOURCE_NAME` |
| `mmapEventTime` | `STRING` | The time of the MMAP event. Required for opening a document in MMAP. | `MMAP_EVENT_TIME` |
| `mmapUrl` | `STRING` | If MMAP is enabled, this is appended to the configured MMAP base URL for linking to an instance of MMAP. | `MMAP_PROXY_URL` |
| `sourceType` | `STRING` | The source of the media. Used to search for similar sources on the document detail view. | `SOURCETYPE` |
| `thumbnail` | `STRING` | A base 64 encoded image to use as a thumbnail for the search result. | `PREVIEW_THUMBNAIL_BASE64` |
| `thumbnailUrl` | `STRING` | The URL of a thumbnail image file (for example, http://example.com/thumbnail.png). The thumbnail images will be displayed in aspect ratio of 16:9. Find needs to be able to access this URL from the browser by using an HTTP GET request. | `THUMBNAIL_URL` |
| `transcript` | `STRING` | A transcript for a document extracted from an audio source. If present, this is printed out on the transcript tab of the document detail view. | `TRANSCRIPTION_CONTENT` |
| `facts` | `RECORD` | Facts extracted from the document. If the field contains `fact_extract_` data, a Facts tab is shown on the document detail view. | `FACTS/*`, `FACTS` |

IDOL Server uses `DateType` fields to populate the `<autn:date>` and `<autn:datestring>` metadata fields for your documents. Find uses the `<autn:date>` tag in the IDOL response as the date of the document on the list of results. Use the `[FieldProcessing]`, `[DateFields]`, and `[SetDateFields]` sections of the IDOL configuration file to specify the fields in your documents that should be treated as `DateType` fields. For more information, see the *IDOL Server Administration Guide*.

# Skills

Claude Code skills for deploying and configuring *demo* instances of OpenText IDOL and OpenText Find. 


The skills make some attempt to prevent passwords/credentials from appearing in the agent session, but as with all LLM based AI there is a possibility that mistakes can happen. Therefore after configuring your demo it is good practice to manually change/revoke passwords. 

The skills do not make any attempt to secure the demo, it is left to you to follow the documentation to secure the deployment.

Some skills will look at the contents of the documents used in the demo. *DO NOT* use these skills with sensitive information as this may end up being sent to the 3rd party agent. 

Each skill is a folder with a `SKILL.md` file. Claude Code loads them automatically for anyone who opens this project, so there is nothing to install. Claude uses a skill when a request matches its `description`.


## IDOL components

| Skill | Use it to |
|---|---|
| `idol-component-setup` | Install, license, configure, start, verify and stop IDOL / Knowledge Discovery components (Content, Community, View, and others). |
| `idol-index` | Index a dataset (IDX file) into Content: field types, reindexing and verification. |

## OpenText Find

| Skill | Use it to |
|---|---|
| `find-setup` | Deploy Find (`find.war`) on top of the IDOL components, and set up its users and roles. |
| `find-customize` | Start here for broad "tailor Find to this data" requests. It points to the skills below. |
| `find-fields-and-filters` | Rename fields, change filters and sort options, and set result tabs (`config.json`). |
| `find-result-templates` | Change result cards and the preview panel with Handlebars templates. |
| `find-dashboard` | Create or change dashboards and their saved searches. |
| `find-branding` | Change logos, highlight colours and the message of the day. |
| `find-ui-check` | Check what a given user actually sees in the Find UI, using a browser. |

## Prerequisites

Most of the skills need a running IDOL environment. Set up the components with `idol-component-setup`, then Find with `find-setup`. `find.war` comes from the Find product zip, or can be built from this repository with Docker using `dev-build-docker/`. The `find-*` customisation skills need a running Find with data in Content.

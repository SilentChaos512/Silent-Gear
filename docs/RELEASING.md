# Releasing

Steps for publishing a release from any branch. The [Publish](../.github/workflows/publish.yml) workflow does the building and uploading; this list covers what it can't.

## Before

1. Rename `## [Unreleased]` in `CHANGELOG.md` to `## [<mc>-<version>] - <date>`, for example `## [26.4-4.5.1] - 2026-12-16`, and set `mod_version` in `gradle.properties` to match.
2. **Wiki:** for each changelog line under Added or Changed that a player or pack maker would notice, check its wiki page in `docs/wiki` and update it in a pull request to `master`. If the change is only on an older branch, say so in the paragraph ("On MC 1.21.1, ...") or under the page's `## Older versions` section. If no page needs a change, nothing to do.
3. **Wiki:** if the release adds a page-sized feature (a new machine, item, gear type or data-pack field) that has no page, add one and list it in `_Sidebar.md`.

## Publish

4. Create a GitHub release on the branch with the tag `v<mc>-<version>`, for example `v26.4-4.5.1`. This tags the commit, so wiki pages can link to source files at that tag, and uploads the jar to Modrinth, CurseForge and the release. (Actions → Publish → Run workflow with "publish" ticked uploads too, but makes no tag or GitHub release.)

## After

5. **Wiki, automatic:** the version table on Home and the Trait List update themselves within a day. To update them now, run Actions → Sync wiki → Run workflow.
6. **Wiki:** if a new release line starts (a new Minecraft version or branch), add its row to the version table on `docs/wiki/Home.md`.

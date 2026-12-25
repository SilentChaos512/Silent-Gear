# Docs

`docs/wiki` holds the source of the [Silent Gear wiki](https://github.com/SilentChaos512/Silent-Gear/wiki). When a change to it lands on `master`, the [Sync wiki](../.github/workflows/wiki-sync.yml) workflow copies it to the wiki.

## Editing the wiki

- Edit the Markdown files in `docs/wiki` and open a pull request. Edits made directly on the wiki website are overwritten the next time that page changes here.
- One file per page. The file name is the page name with spaces replaced by `-`, for example `Repairing-Gear.md` for "Repairing Gear".
- Link to other pages by page name: `[Repairing Gear](Repairing-Gear)`.
- `_Sidebar.md` and `_Footer.md` appear on every page. Add every new page to the sidebar.
- `Trait-List.md` is generated from the mod's data files by `docs/scripts/generate_trait_list.py`. Don't edit it by hand: the sync workflow regenerates it whenever trait, material or part data changes. To update the copy in this folder, run `python3 docs/scripts/generate_trait_list.py` (no extra packages needed).
- The "Latest release" column of the version table on `Home.md` is filled in by `docs/scripts/update_version_table.py` from each branch's `CHANGELOG.md`. The sync workflow runs it daily and on every change here, so a release on any branch shows up on Home within a day. Add a row by hand when a new release line starts.
- The workflow only adds and updates pages. To remove a page, delete the file here and delete the page on the wiki by hand.

## Versions

### Which versions a page describes

- Main pages describe **all of Silent Gear 4** (MC 1.21.1 and the 26.x versions). Where 1.21.1 and 26.x behave differently, say so in the paragraph, for example "On MC 1.21.1, ...".
- Current pages have plain names, such as `Materials` or `Traits`, with no version in the name.

### Older versions

Keep information about older versions; don't delete it.

- **Small differences** (a changed command, a renamed field, an older `/give` syntax) go in a section at the end of the current page, headed `## Older versions`, with a sub-heading per version: `### Silent Gear 3 (MC 1.19–1.20)`.
- **Large differences** (a system that was redesigned, such as materials and parts in 1.14–1.15) get their own page named `Legacy-<Topic>-(SG<n>)`, for example `Legacy-Custom-Parts-(SG1)`. List it on `Legacy.md` and link it from the current page's "Older versions" section.
- If a page is renamed or merged, keep a file at the old name containing one line that links to the new page. GitHub wikis have no redirects, so this keeps links in Discord, CurseForge and old issues working.

### Naming versions

Name the Silent Gear version first and the Minecraft version in brackets: "Silent Gear 4.4 (MC 26.3)", "Silent Gear 3 (MC 1.19–1.20)". The version table on `Home.md` maps one to the other; add a row when a new release line starts.

### Banners

Every content page starts with one of these banners, followed by a blank line.

Current page:

```markdown
> **Applies to:** Silent Gear 4 (MC 1.21.1 and later)
```

Narrow it when a feature is newer, such as `> **Applies to:** Silent Gear 4.2 and later.`

Page not yet checked against Silent Gear 4:

```markdown
> **Not yet reviewed for Silent Gear 4.** Last updated November 2022; some details may be out of date.
```

Legacy page:

```markdown
> **Legacy:** Silent Gear 1.x (MC 1.14–1.15). Not updated. For current versions, see [Materials](Materials).
```

When you review a page against the current version, replace its banner with the "Applies to" one.

## Style

- Start each page with one or two sentences saying what the thing is and what it's for, then how to get it and how to use it.
- Use Silent Gear 4 words: "properties" rather than "stats", "material grader" rather than "part analyzer".
- Show recipes and machine screens with a screenshot or a pointer to JEI/EMI rather than typing out grids.
- Describe how things work, not bug fixes. Version notes are for real changes in behavior or balance, not for things that were broken before.
- Link to source files at a release tag or a commit, not a branch, so the link keeps showing the file it describes.
- Lists of traits and materials should be generated from the mod's data where possible, not edited by hand.

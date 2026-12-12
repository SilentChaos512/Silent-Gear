# Docs

`docs/wiki` holds the source of the [Silent Gear wiki](https://github.com/SilentChaos512/Silent-Gear/wiki). When a change to it lands on `master`, the [Sync wiki](../.github/workflows/wiki-sync.yml) workflow copies it to the wiki.

## Editing the wiki

- Edit the Markdown files in `docs/wiki` and open a pull request. Edits made directly on the wiki website are overwritten the next time that page changes here.
- One file per page. The file name is the page name with spaces replaced by `-`, for example `Repairing-Gear.md` for "Repairing Gear".
- Link to other pages by page name: `[Repairing Gear](Repairing-Gear)`.
- `_Sidebar.md` and `_Footer.md` appear on every page.
- The workflow only adds and updates pages. To remove a page, delete the file here and delete the page on the wiki by hand. Prefer leaving a one-line page that links to its replacement, so old links keep working.
- Pages for older Silent Gear versions are kept, not deleted. List them on `Legacy.md`.

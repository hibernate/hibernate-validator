---
name: prepare-maintenance-branch
description: Prepare local Hibernate Validator maintenance and main branch commits after Jenkins tags a new series release. Use for a branch cut from a Final, CR, Beta, or Alpha tag.
---

# Prepare a Hibernate Validator maintenance branch

Prepare local branches and commits only. Leave publication, GitHub branch protection,
and Jenkins job setup to the maintainer. See [MAINTAINERS.md](../../../MAINTAINERS.md)
for the release workflow.

## Identify the cut

- Use the release tag supplied by the maintainer and derive the maintenance branch
  name from its major and minor version. Jenkins should already have released from
  `main` and set `DEVELOPMENT_VERSION` to the next series snapshot.
- Fetch the tag and upstream `main`. Verify that the tag resolves to the release
  commit on upstream `main`, the tagged root POM matches the tag, and upstream
  `main` has the intended next-series snapshot. Use that upstream state as the
  base for the main-side changes.
- Check for an existing local or upstream maintenance branch. Preserve any
  existing branch and its history. If the branch already exists, establish
  whether this is a continuation of the same cut before making changes.
  Use clean worktrees and preserve the maintainer's local changes.

## Prepare the maintenance branch

1. Create the local `major.minor` branch at the tagged release commit. For a
   `major.minor.0.Final` cut, use `major.minor.1-SNAPSHOT`. For a
   `major.minor.0.CR*`, `.Beta*`, or `.Alpha*` cut, use
   `major.minor.0-SNAPSHOT`.
2. From the clean maintenance worktree root, run
   [update-version.sh](https://github.com/hibernate/hibernate-release-scripts/blob/main/update-version.sh)
   from a local checkout of the release scripts. For example, after cutting
   `9.1` from `9.1.0.Final`:

   ```bash
   /path/to/hibernate-release-scripts/update-version.sh \
     -m "Switch to 9.1.1-SNAPSHOT" validator 9.1.1-SNAPSHOT
   ```

   The script takes its workspace from `WORKSPACE` when set and otherwise uses
   the current directory. Run it with the maintenance worktree as its workspace.
   It creates the version commit with `git commit -a`.
3. Configure `jenkins/release/Jenkinsfile` for the tag type. For Final, enable
   `RELEASE_ON_SCHEDULE`, the `FULLY_AUTOMATIC` parameter, and the associated
   validation stage. For CR, Beta, and Alpha, keep scheduling disabled and
   the automatic parameter and stage inactive. Commit any Jenkins changes locally
   after the version commit.
4. Preserve the outgoing series' migration and What's New guides. Check that the
   root POM's `previous.stable` points to the latest Final in the series preceding
   the maintenance series. Commit any baseline correction locally.

## Prepare main

- Reset `documentation/src/main/asciidoc/whats-new/index.adoc` to its title
  and attributes. Reset `documentation/src/main/asciidoc/migration/index.adoc`
  to its reusable header, introduction, and section scaffolding. Remove outgoing
  series notes from both guides and preserve any content already added for the
  incoming series.
- Set `previous.stable` to the latest Final of the outgoing series when available.
  For a prerelease cut, defer the change until that series has a Final. The
  property controls both the migration guide's source series and the
  `japicmp` baseline.
- Include the new branch in the nightly reproducibility matrix and the
  branch-targeted Maven Dependabot configuration on main, with the matching
  commit-message prefix. Use the existing configuration for comparable maintained
  branches as a template and preserve their entries.
- Commit the main-side changes locally.

## Verify the prepared commits

- Confirm the first maintenance commit has the tagged release commit as its
  parent. Review both branch diffs against their respective bases and check the
  reactor POM versions and release scheduling settings.
- Build the guides on both branches when the build environment supports it.
  Verify the rendered series labels and that the maintenance guides retain the
  outgoing series notes.
- Report the branch names, local commit IDs, verification results, and any
  deferred baseline update. The maintainer handles publication and remote setup.

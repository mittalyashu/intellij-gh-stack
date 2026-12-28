# Changelog

All notable changes to this plugin are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- List every tracked stack beside the current stack in the **Stack** panel, so switching stacks no longer needs the **All stacks** dialog
- Prune a dangling local stack from the **All stacks** context menu when all of its branches are gone, so merged stacks stop lingering in local tracking
- Unstack any tracked stack from the **All stacks** context menu, removing only its local tracking metadata while its branches and pull requests stay on GitHub
- Rename a layer's branch from its context menu, showing the `git` and `gh stack` commands before running them; the stack is unstacked and re-initialized locally, uncommitted changes are stashed and restored like a rebase, and the option is disabled for layers that already have a pull request
- Cancel a running stack rebase from the **Cancel rebase** toolbar action or the progress popup, restoring the branches the cancelled command already changed and reapplying a stash that was made for it
- Show a layer's commits from its context menu: **Show commits** opens the Git Log in a new tab filtered to that layer's branch, leaving the existing Log tab's filters untouched
- Show a **Branch deleted** badge on layers in the **Current stack** whose local branch no longer exists, so a deleted branch is visible without checking out the stack

### Changed

- Follow the repository of the file selected in the editor by default, keeping the previously followed repository when the file is outside every Git root, and add an **Auto (follow current file)** entry to the repository selector so the panel can return to that mode after pinning a repository
- Move the **Rebase stack** action from the panel toolbar into the **Current stack** header, next to its title, keeping its rebase variants in one dropdown
- Move **Continue rebase** and **Abort rebase** into the **Current stack** header after the **Rebase stack** button, so the paused-rebase actions sit with the stack they rebase
- Move the **Add branch** plus icon from the panel toolbar into the **Current stack** header, before the **Rebase stack** button, so adding a branch on top sits with the stack it grows
- Display branches in the **Current stack** area in stack order with the top branch at the top and the trunk branch at the bottom
- Draw the **Current stack** branches as a commit graph, with a vertical lane and a node per branch, so the stack's flow from the trunk up to the top branch is visible at a glance
- Initialize stack now opens a dialog to choose the trunk/base branch, adopt an existing local branch or name a new one, and unstack an existing stack first when the current branch is already part of one

### Fixed

- Kill the whole `gh` process tree when a command times out, so a timed-out rebase cannot leave a `git` child running after the panel reports the failure
- Enable the **Checkout** action on the trunk row of the current stack's context menu, running `gh stack trunk` instead of `gh stack checkout <trunk>`
- Show each `gh` command in the **Console** tab as soon as it starts, so a cancelled rebase and its cleanup remain visible even after the process is killed
- Keep the **Rename branch** dialog's command preview steady while typing: it updates without re-wrapping the description or resizing on every keystroke
- Stop using the deprecated `Disposer.isDisposed` API in the **Stack** and **Console** panels
- Show the **Show commits** warning through the plugin's own notification group instead of an internal VCS Log API, so plugin verification passes on newer IDEs

## [0.1.0]

Initial release. A thin IntelliJ wrapper around the GitHub CLI
[`gh stack`](https://github.com/github/gh-stack) extension.

### Added

- View the current stacked PR chain in a dedicated **GH Stack** tool window
- Per-layer PR number, current branch, and merged / queued / needs-rebase status
- Check out a specific layer
- Copy the selected branch name from the stack list with Ctrl/Command+C
- Explain every panel action with a tooltip, including the `gh stack` command it runs in a code block
- Add a branch on top of the stack
- Initialize a new stack
- Rebase the stack (whole, upstack, downstack, or without trunk), plus continue and abort
- Rebase from a specific layer upward by right-clicking it in the stack list
- Prompt to enable `git rerere` before initializing or rebasing a stack, so repeated conflict resolutions are reused
- Optional stash of uncommitted changes and untracked files around a rebase (ask / always / never)
- Switch between locally tracked stacks
- Repository selector in the panel to switch between the project repository and its Git submodules
- Settings to configure the `gh` executable path
- Show the detected `gh` CLI and `gh stack` extension versions in the settings panel
- Log every `gh` command with its output and exit code in the **Console** tab of the **GH Stack** tool window

[Unreleased]: https://github.com/mittalyashu/intellij-gh-stack/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/mittalyashu/intellij-gh-stack/releases/tag/v0.1.0

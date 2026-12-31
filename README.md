<div align="center">

<img src="src/main/resources/META-INF/pluginIcon.svg" width="88" alt="GH Stack logo">

# GH Stack for IntelliJ

**Stacked pull requests, without leaving your IDE.**

See your whole stack, jump between layers, and rebase — with buttons, in the
**GH Stack** tool window (bottom stripe). Every button runs the same
[`gh stack`](https://github.com/github/gh-stack) command you would type in a
terminal, so you can switch back and forth at any point. No account, no server,
no token in the plugin: it uses your own `gh` and your own login.

[![IntelliJ IDEA 2024.3+](https://img.shields.io/badge/IntelliJ%20IDEA-2024.3%2B-000?logo=intellijidea)](#requirements)
[![gh-stack v0.2.0+](https://img.shields.io/badge/gh--stack-v0.2.0%2B-8250DF?logo=github)](https://github.com/github/gh-stack)
[![License: Apache 2.0](https://img.shields.io/github/license/mittalyashu/intellij-gh-stack)](LICENSE)

[Why you'd want this](#why-youd-want-this) · [Feature tour](#feature-tour) · [Quick start](#quick-start) · [Every button is a command](#every-button-is-a-command) · [Changelog](CHANGELOG.md)

</div>

<!--
  Screenshot: drop one in here (e.g. docs/stack.png) showing the GH Stack
  tool window — the current stack as a graph next to the All stacks column.
  <img src="docs/stack.png" alt="The GH Stack tool window: the current stack as a commit graph, with the All stacks column beside it">
-->

## What's a "stack", in 30 seconds?

Instead of one giant pull request, you split the work into small layers —
each a branch with its own pull request, sitting on top of the one below:

```
main (trunk)
 └─ feat/api        #12  ← bottom layer
     └─ feat/ui     #13
         └─ feat/tests   #14  ← you are here (HEAD)
```

Each layer can be reviewed, approved, and merged on its own — but change
something in a lower layer and everything above it needs a rebase. That's the
part people usually manage from a terminal, switching back and forth. This
plugin puts that view and those actions in the IDE.

## Why you'd want this

- **The whole stack at a glance.** A commit graph in stack order — top layer
  at the top, trunk at the bottom — with each layer's PR number and its
  merged / queued / needs-rebase status. The view refreshes as your branches
  and Git state change.
- **The terminal, with buttons.** Every action is a real `gh stack` command.
  Hover anything and the tooltip tells you what it does *and* the exact
  command it will run; the **Console** tab keeps every command, its output,
  and its exit code. Nothing happens behind your back.
- **Rebasing doesn't eat your work.** If you have uncommitted changes, you're
  asked whether to stash them around a rebase or rename and restore them
  afterwards (ask / always / never, in settings). If a rebase stops on
  conflicts, you can continue, abort, or cancel it — cancelling also undoes
  the branches it already changed and reapplies the stash it made.
- **Several stacks, several repos.** Switch between locally tracked stacks
  from the **All stacks** column right beside the current one, and prune
  stacks whose branches are all gone so merged work stops lingering. The
  panel follows the repository of the file open in your editor by default,
  or you can pin it to the project repo, a submodule, or any other Git root.
- **Nothing in between.** It talks to `gh` in the selected repository — it
  does not reimplement stacked PRs, store your token, or run a server of its
  own. Your `gh` login is the login.

## Feature tour

### See the stack

- **The current stack as a graph**, with a vertical lane and a node per
  branch, so the flow from trunk to top is obvious at a glance. Per layer:
  branch name, PR number (`#123`), the layer you're on, and merged / queued /
  needs-rebase status.
- **Copy a branch name** with `Ctrl/Command+C` straight from the stack list —
  handy for pasting into a terminal or a PR comment.
- **Show commits** from a layer's context menu opens a new Git Log tab
  filtered to that layer's branch, leaving the existing Log tab's filters
  untouched.
- **Clear next steps, not cryptic errors.** If `gh` is missing, the
  `gh stack` extension isn't installed, or the current branch isn't in a
  stack, the panel says so and tells you the command to fix it.

### Move around, grow the stack

- **Check out any layer or the trunk** in one click (`gh stack checkout
  <branch>` or `gh stack trunk`) instead of remembering names and typing them.
- **Start a new stack** from the current branch, or **add a branch on top**
  of the stack when your next layer is ready.
- **Rename a layer's branch** from its context menu. The dialog shows the
  `git` and `gh stack` commands before anything runs; the stack is unstacked
  and re-initialized locally, other layers and their PRs stay as they are,
  and uncommitted changes are stashed and restored like a rebase. Layers that
  already have a PR are excluded — GitHub closes a PR when its branch is
  renamed.

### Rebase only what changed

- **Whole stack, upstack, downstack, or without trunk** — from the *Rebase
  stack* dropdown in the **Current stack** header, or **right-click any
  layer** to rebase from that layer upward.
- **Continue, abort, or cancel** a running rebase. Cancel restores the
  branches the cancelled command already changed.
- **Stash around the rebase** if your working tree is dirty (your choice,
  remembered per settings), and a one-time prompt to enable **`git rerere`**
  so repeated conflict resolutions are reused instead of re-solved.

### Juggle stacks and repositories

- **All stacks column** beside the current stack: every locally tracked
  stack, one click to switch (`gh stack checkout`).
- **Prune a dangling stack** whose branches are all gone — removes only the
  local tracking metadata; nothing is deleted on GitHub.
- **Unstack a stack** from the **All stacks** context menu — removes its
  local tracking metadata only; its branches and pull requests stay on
  GitHub, and `gh stack init` can re-add it later.
- **Follows your editor, or pin it.** By default the panel tracks the repo of
  the file you have open (and stays put when a file is outside every Git
  root). Pin it to the project repository or a submodule whenever a
  monorepo makes the default wrong.

### Nothing hidden

- **Console tab** logs every `gh` invocation with its output and exit code —
  so what the buttons did is always auditable, even after a cancel. Logging
  level (off / commands only / full output) is yours to set.
- **Tooltips explain every action**, including the command it runs.
- **Settings shows what it detected**: your `gh` and `gh stack` versions, and
  you can point it at a `gh` executable that isn't on the IDE's `PATH`.

## Quick start

1. Install [`gh`](https://cli.github.com/) and the extension, then sign in:
   `gh extension install github/gh-stack` and `gh auth login`.
2. Open the **GH Stack** tool window (bottom stripe) — the **Stack** tab
   shows your current stack as a graph; the **Console** tab logs every command.
3. **Initialize stack** to start from the current branch, then **Add branch**
   as you create each new layer.
4. Click a layer to check it out, or **Rebase stack** when a lower layer changes.
5. Working across repos? Leave the repository selector on
   **Auto (follow current file)**, or pin it to a submodule from the panel.

## Every button is a command

| Action | Command |
|---|---|
| View the stack | `gh stack view --json` |
| Initialize a stack | `gh stack init <branch>` |
| Add a branch on top | `gh stack add <branch>` |
| Check out a layer / switch stack | `gh stack checkout <branch>` |
| Check out the trunk | `gh stack trunk` |
| Rebase the whole stack | `gh stack rebase` |
| Rebase current branch to top | `gh stack rebase --upstack` |
| Rebase trunk to current branch | `gh stack rebase --downstack` |
| Rebase without trunk | `gh stack rebase --no-trunk` |
| Rebase from a layer upward | `gh stack rebase <branch> --upstack` |
| Continue / abort a paused rebase | `gh stack rebase --continue` / `--abort` |
| Cancel a running rebase | cleanup runs `gh stack rebase --abort`, restores changed branches and any stash |
| Rename a layer's branch | unstack locally, rename with `git`, re-initialize with `gh stack init` — the exact commands are previewed in the dialog first |
| Prune a dangling local stack | `gh stack unstack <stack> --local` |
| Unstack a stack | `gh stack unstack <stack> --local` |

Around rebases and renames the plugin can also `git stash` your uncommitted
changes (including untracked files) and restore them afterwards, and prompt
once to enable `git rerere` — the same thing you'd do by hand in a terminal.

## Requirements

- **IntelliJ IDEA 2024.3 or later**.
- **[GitHub CLI](https://cli.github.com/)** on your `PATH` — or set its path
  explicitly under **Settings → Tools → GH Stack** (leave empty to auto-detect).
- **The `gh stack` extension**, v0.2.0 or later:
  `gh extension install github/gh-stack`
- **A signed-in `gh`**: `gh auth login`

## Install a local build

```bash
./gradlew buildPlugin
```

Then in IntelliJ: **Settings → Plugins → gear → Install Plugin from Disk…**
and pick the zip under `build/distributions/`.

Or run it straight from source — that starts a sandbox IDE with the plugin
installed:

```bash
./gradlew runIde
./gradlew test   # unit tests
```

## Settings worth knowing

Under **Settings → Tools → GH Stack**:

| Setting | What it does |
|---|---|
| GitHub CLI (`gh`) path | Leave empty to auto-detect `gh` on `PATH`; set it if the IDE can't find it |
| Uncommitted changes before rebase or rename | Ask each time / always stash and restore / never stash |
| Command log | Off / commands and errors / commands and full output, in the **Console** tab |
| Feature flags → Drop this branch from the stack | Off by default; turn it on to show the **Drop this branch** context-menu action |

The panel also shows the detected `gh` and `gh stack` versions, with a
*Check again* button.

## A note on how this is built

I use `gh stack` heavily every day across multiple repositories, kept
switching between terminal and editor, and ended up building the IDE support
I wished existed. This plugin grew out of that daily use — it's built around
real workflows, not hypothetical ones.

Full disclosure: the repository makes heavy use of AI assistance, and I'm
still learning Kotlin and the IntelliJ Platform APIs as I go. I review and
test what goes in and use the result for real work, but the code may not
always be idiomatic yet — issues and PRs suggesting cleaner approaches are
very welcome.

## Support

If this saves you terminal trips, chipping in helps keep it going. Thank you!

[![Buy me a coffee](https://img.shields.io/badge/buy%20me%20a%20coffee-ffdd00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://payments.cashfree.com/forms/intellij-gh-stack)

Bugs and ideas: [GitHub Issues](https://github.com/mittalyashu/intellij-gh-stack/issues).
Changes are tracked in the [Changelog](CHANGELOG.md).

## License

[Apache License 2.0](LICENSE)

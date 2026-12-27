package com.github.mittalyashu.ghstack.ui

import com.github.mittalyashu.ghstack.GhStackBundle
import com.intellij.openapi.actionSystem.ActionGroup
import com.intellij.openapi.actionSystem.ActionToolbar
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.util.Disposer
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.ui.components.JBLabel
import java.awt.Component
import java.awt.Container

class CurrentStackHeaderTest : BasePlatformTestCase() {
    fun testRebaseActionSitsNextToCurrentStackTitle() {
        val panel = GhStackPanel(project)
        Disposer.register(testRootDisposable, panel)

        val title = findComponent(panel) {
            it is JBLabel && it.text == GhStackBundle.message("panel.current.stack.title")
        }
        assertNotNull("The current stack title is missing", title)

        val rebaseToolbars = rebaseToolbars(panel)
        assertEquals("The rebase action should appear exactly once", 1, rebaseToolbars.size)
        assertTrue(
            "The rebase action should sit in the current stack header",
            isDescendant(title!!.parent, rebaseToolbars.single().component),
        )
    }

    fun testCancelContinueAndAbortSitAfterRebaseInTheCurrentStackHeader() {
        val panel = GhStackPanel(project)
        Disposer.register(testRootDisposable, panel)

        val title = findComponent(panel) {
            it is JBLabel && it.text == GhStackBundle.message("panel.current.stack.title")
        }
        assertNotNull("The current stack title is missing", title)

        val headerToolbars = rebaseToolbars(panel)
        assertEquals("The rebase actions should appear exactly once", 1, headerToolbars.size)
        val headerToolbar = headerToolbars.single()
        assertTrue(
            "The rebase actions should sit in the current stack header",
            isDescendant(title!!.parent, headerToolbar.component),
        )

        val labels = headerToolbar.actionGroup.getChildren(null).map { it.templatePresentation.text }
        assertEquals(
            listOf(
                GhStackBundle.message("panel.add.branch"),
                GhStackBundle.message("panel.rebase"),
                GhStackBundle.message("panel.rebase.cancel"),
                GhStackBundle.message("panel.rebase.continue"),
                GhStackBundle.message("panel.rebase.abort"),
            ),
            labels,
        )
    }

    fun testContinueAndAbortLeaveThePanelToolbar() {
        val panel = GhStackPanel(project)
        Disposer.register(testRootDisposable, panel)

        val panelToolbar = toolbars(panel).single { toolbar ->
            toolbar.actionGroup.getChildren(null).any {
                it.templatePresentation.text == GhStackBundle.message("panel.refresh")
            }
        }
        val labels = panelToolbar.actionGroup.getChildren(null).map { it.templatePresentation.text }
        assertFalse(
            "Continue rebase should only appear in the current stack header",
            labels.contains(GhStackBundle.message("panel.rebase.continue")),
        )
        assertFalse(
            "Abort rebase should only appear in the current stack header",
            labels.contains(GhStackBundle.message("panel.rebase.abort")),
        )
    }

    fun testAddBranchSitsInTheCurrentStackHeader() {
        val panel = GhStackPanel(project)
        Disposer.register(testRootDisposable, panel)

        val title = findComponent(panel) {
            it is JBLabel && it.text == GhStackBundle.message("panel.current.stack.title")
        }
        assertNotNull("The current stack title is missing", title)

        val addToolbars = toolbarsWithAction(panel, GhStackBundle.message("panel.add.branch"))
        assertEquals("The add branch action should appear exactly once", 1, addToolbars.size)
        assertTrue(
            "The add branch action should sit in the current stack header",
            isDescendant(title!!.parent, addToolbars.single().component),
        )
    }

    fun testAddBranchLeavesThePanelToolbar() {
        val panel = GhStackPanel(project)
        Disposer.register(testRootDisposable, panel)

        val panelToolbar = toolbars(panel).single { toolbar ->
            toolbar.actionGroup.getChildren(null).any {
                it.templatePresentation.text == GhStackBundle.message("panel.refresh")
            }
        }
        val labels = panelToolbar.actionGroup.getChildren(null).map { it.templatePresentation.text }
        assertFalse(
            "Add branch should only appear in the current stack header",
            labels.contains(GhStackBundle.message("panel.add.branch")),
        )
        assertEquals(
            listOf(
                GhStackBundle.message("panel.refresh"),
                GhStackBundle.message("panel.init.stack"),
            ),
            labels,
        )
    }

    fun testRebaseVariantsStayInASingleDropdown() {
        val panel = GhStackPanel(project)
        Disposer.register(testRootDisposable, panel)

        val children = rebaseToolbars(panel).single().actionGroup.getChildren(null)
        assertEquals("The header should show five buttons", 5, children.size)
        val rebaseGroup = children[1] as? DefaultActionGroup
        assertNotNull("The rebase action should be a dropdown group", rebaseGroup)
        assertEquals(GhStackBundle.message("panel.rebase"), rebaseGroup!!.templatePresentation.text)
        assertTrue("The rebase group should open as a popup", rebaseGroup.isPopup)
        assertEquals("Every rebase variant should stay in the dropdown", 4, rebaseGroup.getChildren(null).size)
    }

    /** Toolbars whose root group contains an action with [text]. */
    private fun toolbarsWithAction(root: Component, text: String): List<ActionToolbar> =
        toolbars(root).filter { toolbar ->
            toolbar.actionGroup.getChildren(null).any { it.templatePresentation.text == text }
        }

    /** Toolbars whose root group wraps the "Rebase stack" group, i.e. the one that shows it as a dropdown. */
    private fun rebaseToolbars(root: Component): List<ActionToolbar> {
        val rebaseText = GhStackBundle.message("panel.rebase")
        return toolbars(root).filter { toolbar ->
            toolbar.actionGroup.getChildren(null).any { child ->
                child is ActionGroup && child.templatePresentation.text == rebaseText
            }
        }
    }

    private fun findComponent(root: Component, predicate: (Component) -> Boolean): Component? {
        if (predicate(root)) return root
        if (root is Container) {
            root.components.forEach { child -> findComponent(child, predicate)?.let { return it } }
        }
        return null
    }

    private fun toolbars(root: Component): List<ActionToolbar> = buildList {
        if (root is ActionToolbar) add(root)
        if (root is Container) root.components.forEach { addAll(toolbars(it)) }
    }

    private fun isDescendant(ancestor: Component, component: Component): Boolean {
        var current: Component? = component
        while (current != null) {
            if (current == ancestor) return true
            current = current.parent
        }
        return false
    }
}

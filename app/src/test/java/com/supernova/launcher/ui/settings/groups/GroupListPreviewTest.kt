package com.supernova.launcher.ui.settings.groups

import org.junit.Assert.assertEquals
import org.junit.Test

class GroupListPreviewTest {

    private fun preview(
        all: String? = "All", work: String? = "Work", defaultTab: String = "", allIndex: Int = 0
    ) =
        GroupListRow.Preview(
            all = all,
            work = work,
            allIndex = allIndex,
            tabs = listOf("Games", "Social"),
            tabIds = listOf("g", "s"),
            defaultTab = defaultTab,
            apps = emptyList(),
            barHidden = false
        )

    @Test
    fun workChipFollowsTheGroupTabs() {
        assertEquals(listOf("All", "Games", "Social", "Work"), preview().labels)
    }

    @Test
    fun defaultTabIsPickedOutWhereverItSits() {
        assertEquals(2, preview(defaultTab = "s").selected)
        assertEquals(1, preview(all = null, defaultTab = "s").selected)
    }

    @Test
    fun noDefaultPicksTheFirstChip() {
        assertEquals(0, preview().selected)
        assertEquals(listOf("Games", "Social"), preview(all = null, work = null).labels)
    }

    @Test
    fun allChipSitsAtItsReorderablePlace() {
        assertEquals(listOf("Games", "All", "Social", "Work"), preview(allIndex = 1).labels)
        // No default tab picks All, wherever it sits.
        assertEquals(1, preview(allIndex = 1).selected)
    }
}

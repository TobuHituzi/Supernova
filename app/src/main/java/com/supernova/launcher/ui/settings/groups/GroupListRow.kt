package com.supernova.launcher.ui.settings.groups

import androidx.annotation.StringRes
import com.supernova.launcher.data.DrawerGroup
import com.supernova.launcher.data.DrawerGroupType
import com.supernova.launcher.data.LaunchableApp

// One line of the Drawer groups page's list. Each keeps one key for as long
// as it is on the page, so a change moves and rebinds rows rather than
// redrawing the list.
sealed class GroupListRow {
    abstract val key: String

    // ドロワーのタブバーをグループ設定どおりに並べたプレビュー。「すべて」と
    // Work タブ、グループタブを含み、ドロワーが開くタブを選んだ状態にする。
    data class Preview(
        val allLabel: String?,
        val workLabel: String?,
        // 並べ替え可能なタブ（グループタブ）の中での「すべて」の位置。
        val allIndex: Int,
        val tabs: List<String>,
        // グループタブの id と、既定タブの id（Pref.drawerDefaultTab）。
        val tabIds: List<String>,
        val defaultTab: String,
        val apps: List<LaunchableApp>,
        val barHidden: Boolean
    ) : GroupListRow() {
        override val key: String get() = "preview"

        private fun entries(): List<Pair<String, String>> {
            val cells = tabs.mapIndexed { i, name -> tabIds.getOrNull(i).orEmpty() to name }.toMutableList()
            if (allLabel != null) cells.add(allIndex.coerceIn(0, cells.size), "" to allLabel)
            if (workLabel != null) {
                val at = if (allLabel != null) cells.indexOfFirst { it.first == "" }.coerceAtLeast(0) + 1 else 0
                cells.add(at.coerceIn(0, cells.size), WORK_ID to workLabel)
            }
            return cells
        }

        val labels: List<String> get() = entries().map { it.second }

        // 既定タブ。空文字は「すべて」を表す。未指定なら先頭。
        val selected: Int
            get() {
                val cells = entries()
                val wanted = defaultTab
                val index = if (wanted.isEmpty()) cells.indexOfFirst { it.first == "" }
                else cells.indexOfFirst { it.first == wanted }
                return if (index < 0) 0 else index
            }

        private companion object {
            const val WORK_ID = "\u0000work"
        }
    }

    data class Header(@StringRes val title: Int) : GroupListRow() {
        override val key: String get() = "header:$title"
    }

    // A tab or a folder: its apps (a tab's first few are its picture), the
    // drawer folders a tab holds, whether its apps stay in the main tab too,
    // and whether the drawer opens on it.
    data class Group(
        val group: DrawerGroup,
        val members: List<LaunchableApp>,
        val folders: Int,
        val kept: Boolean,
        val isDefault: Boolean
    ) : GroupListRow() {
        override val key: String get() = "group:${group.id}"
    }

    // New tab / New folder, the last row of its card.
    data class Add(val type: DrawerGroupType) : GroupListRow() {
        override val key: String get() = "add:$type"
    }

    // A line of help: under a card, or opening the empty page.
    data class Caption(@StringRes val text: Int) : GroupListRow() {
        override val key: String get() = "caption:$text"
    }

    // The empty page's card for one kind of group: what it is, and its
    // New button.
    data class Empty(val type: DrawerGroupType) : GroupListRow() {
        override val key: String get() = "empty:$type"
    }
}

package com.supernova.launcher.ui

// The drawer's tab bar in order: the user's group tabs with the main
// (All) tab at its reorderable place among them (allIndex, counted in
// group tabs; 0 puts All first), then Work, then Private, so the first
// swipe from All reaches the user's own first tab (#587) while All stays
// where the user dragged it. The drawer, its settings preview and the
// Drawer groups page all build their bars from here.
sealed class DrawerTabSlot<out T> {
    data object All : DrawerTabSlot<Nothing>()
    data class Group<T>(val group: T) : DrawerTabSlot<T>()
    data object Work : DrawerTabSlot<Nothing>()
    data object Private : DrawerTabSlot<Nothing>()

    companion object {
        fun <T> order(
            all: Boolean,
            groups: List<T>,
            work: Boolean,
            private: Boolean,
            allIndex: Int = 0
        ): List<DrawerTabSlot<T>> = buildList {
            groups.forEach { add(Group(it)) }
            if (all) add(allIndex.coerceIn(0, groups.size), All)
            if (work) add(Work)
            if (private) add(Private)
        }
    }
}

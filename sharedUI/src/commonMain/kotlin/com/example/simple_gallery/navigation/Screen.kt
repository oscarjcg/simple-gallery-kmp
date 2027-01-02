package com.example.simple_gallery.navigation

import androidx.navigation3.runtime.NavKey
import com.example.simple_gallery.data.Category
import kotlinx.serialization.Serializable

/** Everything a tab can show. Serializable, so open screens are restored after Android closes the app. */
@Serializable
sealed interface Screen : NavKey {
    @Serializable
    data object Discover : Screen

    @Serializable
    data object Browse : Screen

    @Serializable
    data object Search : Screen

    @Serializable
    data class CategoryDetail(val category: Category) : Screen
}

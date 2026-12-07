package com.example.newsapplication.designsystem.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.newsapplication.R

enum class NewsDestination {
    NEWS, BOOKMARKS, PROFILE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleLarge
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
fun NewsBottomBar(
    selected: NewsDestination,
    onSelect: (NewsDestination) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.primary) {
        NewsBottomBarItem(
            selected = selected == NewsDestination.NEWS,
            icon = Icons.Outlined.Home,
            label = stringResource(R.string.nav_home),
            onClick = { onSelect(NewsDestination.NEWS) }
        )
        NewsBottomBarItem(
            selected = selected == NewsDestination.BOOKMARKS,
            icon = Icons.Outlined.Bookmark,
            label = stringResource(R.string.nav_bookmarks),
            onClick = { onSelect(NewsDestination.BOOKMARKS) }
        )
        NewsBottomBarItem(
            selected = selected == NewsDestination.PROFILE,
            icon = Icons.Outlined.Person,
            label = stringResource(R.string.nav_profile),
            onClick = { onSelect(NewsDestination.PROFILE) }
        )
    }
}

@Composable
private fun RowScope.NewsBottomBarItem(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
            selectedTextColor = MaterialTheme.colorScheme.onPrimary,
            unselectedIconColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f),
            unselectedTextColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f),
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
        )
    )
}

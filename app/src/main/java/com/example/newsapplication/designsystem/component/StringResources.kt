package com.example.newsapplication.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

@Composable
fun stringResourceOrNull(@StringRes id: Int?): String? = id?.let { stringResource(it) }

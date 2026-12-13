package com.roberrini.audiopro.ui

import android.view.ContextThemeWrapper
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.mediarouter.app.MediaRouteButton
import com.google.android.gms.cast.framework.CastButtonFactory

/** Google's cast icon. It opens the device picker, which lists speaker groups too. */
@Composable
fun CastButton(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            // The picker dialog needs an AppCompat theme; the app itself is plain Compose.
            MediaRouteButton(ContextThemeWrapper(context, androidx.appcompat.R.style.Theme_AppCompat)).also {
                runCatching { CastButtonFactory.setUpMediaRouteButton(context.applicationContext, it) }
            }
        },
    )
}

package com.example.simple_gallery.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.simple_gallery.theme.GalleryColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import simple_gallery.sharedui.generated.resources.Res
import simple_gallery.sharedui.generated.resources.ic_cube
import simple_gallery.sharedui.generated.resources.try_again

@Composable
fun ErrorMessage(title: String, message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_cube),
            contentDescription = null,
            tint = GalleryColors.TextMuted,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(24.dp))
        Text(text = title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = GalleryColors.TextSoft,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onRetry,
            contentPadding = PaddingValues(horizontal = 24.dp),
            modifier = Modifier.heightIn(min = 50.dp),
        ) {
            Text(stringResource(Res.string.try_again))
        }
    }
}

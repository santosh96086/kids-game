package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AnimalId
import com.example.model.CharacterMood
import com.example.ui.characters.AnimalCharacterView
import com.example.ui.components.BigPillButton
import com.example.ui.components.BundledBackdropImage
import com.example.ui.theme.KidPalette

@Composable
fun TimeUpLockScreen(
    onOpenParentControl: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        BundledBackdropImage(
            resId = R.drawable.img_bg_night_1798353151587,
            contentDescription = "Peaceful bedtime night forest",
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(28.dp),
        ) {
            AnimalCharacterView(
                animalId = AnimalId.LION,
                mood = CharacterMood.SLEEPING,
                modifier = Modifier.size(220.dp),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "आराम का समय हो गया!",
                style = MaterialTheme.typography.displayMedium.copy(color = KidPalette.MoonGlow),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Play time is over! Time to rest your eyes.",
                style = MaterialTheme.typography.titleMedium.copy(color = Color.White.copy(alpha = 0.9f)),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))
            BigPillButton(
                text = "Parent Unlock",
                icon = Icons.Rounded.LockOpen,
                topColor = KidPalette.GrapePurple,
                bottomColor = KidPalette.GrapeShadow,
                onClick = onOpenParentControl,
                testTag = "time_up_parent_unlock",
                modifier = Modifier.fillMaxWidth(0.75f),
            )
        }
    }
}

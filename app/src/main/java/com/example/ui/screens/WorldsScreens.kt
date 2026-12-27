package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ParentSettings
import com.example.model.AnimalCatalog
import com.example.model.AnimalId
import com.example.model.CharacterMood
import com.example.model.LanguageMode
import com.example.ui.characters.AnimalCharacterView
import com.example.ui.components.BigPillButton
import com.example.ui.components.BundledBackdropImage
import com.example.ui.components.RoundNavButton
import com.example.ui.theme.KidPalette
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.WarmCocoa

@Composable
fun AnimalFriendsScreen(
    settings: ParentSettings,
    friendsDancing: Boolean,
    activeFriendId: AnimalId?,
    onTapFriend: (AnimalId) -> Unit,
    onToggleDanceAll: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val friends = AnimalCatalog.friendsGroup

    Box(modifier = modifier.fillMaxSize()) {
        BundledBackdropImage(
            resId = R.drawable.img_bg_meadow_1798353148224,
            contentDescription = "Meadow playground for Animal Friends",
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                RoundNavButton(onClick = onBack, testTag = "friends_back_button")
                Spacer(Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    modifier = Modifier.weight(1f).border(2.5.dp, SkyBlue, RoundedCornerShape(22.dp)),
                ) {
                    Text(
                        text = if (settings.languageMode == LanguageMode.ENGLISH) "Animal Friends" else "सभी दोस्त एक साथ!",
                        style = MaterialTheme.typography.headlineMedium.copy(color = WarmCocoa),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                    )
                }
            }

            Text(
                text = if (settings.languageMode == LanguageMode.ENGLISH) "Tap any friend to say hello!" else "किसी भी दोस्त को छुएं!",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(friends, key = { it.id.name }) { animal ->
                    val mood = when {
                        activeFriendId == animal.id -> CharacterMood.SOUND_PLAYING
                        friendsDancing -> CharacterMood.DANCING
                        else -> CharacterMood.IDLE
                    }
                    Surface(
                        onClick = { onTapFriend(animal.id) },
                        shape = RoundedCornerShape(26.dp),
                        color = Color.White.copy(alpha = 0.88f),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.95f)
                            .testTag("friend_card_${animal.id.name.lowercase()}")
                            .border(3.dp, if (activeFriendId == animal.id) KidPalette.SunshineGold else Color.White, RoundedCornerShape(26.dp)),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxSize().padding(8.dp),
                        ) {
                            AnimalCharacterView(
                                animalId = animal.id,
                                mood = mood,
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                            Text(
                                text = animal.displayName(settings.languageMode),
                                style = MaterialTheme.typography.titleMedium.copy(color = WarmCocoa, fontSize = 14.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            BigPillButton(
                text = if (friendsDancing) "Stop Music" else "Dance Party Together!",
                icon = if (friendsDancing) Icons.Rounded.Stop else Icons.Rounded.MusicNote,
                topColor = if (friendsDancing) KidPalette.CoralRed else SkyBlue,
                bottomColor = if (friendsDancing) KidPalette.CoralShadow else SkyBlueDark,
                onClick = onToggleDanceAll,
                testTag = "friends_dance_all_button",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
            )
        }
    }
}

@Composable
fun InsectWorldScreen(
    settings: ParentSettings,
    activeInsectId: AnimalId?,
    onTapInsect: (AnimalId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val insects = AnimalCatalog.insects

    Box(modifier = modifier.fillMaxSize()) {
        BundledBackdropImage(
            resId = R.drawable.img_bg_insects_1798353150445,
            contentDescription = "Giant flower garden insect world",
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                RoundNavButton(onClick = onBack, testTag = "insect_back_button")
                Spacer(Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    modifier = Modifier.weight(1f).border(2.5.dp, KidPalette.GrapePurple, RoundedCornerShape(22.dp)),
                ) {
                    Text(
                        text = if (settings.languageMode == LanguageMode.ENGLISH) "Insect World" else "तितली, चींटी और मधुमक्खी!",
                        style = MaterialTheme.typography.headlineMedium.copy(color = WarmCocoa, fontSize = 18.sp),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                insects.forEach { insect ->
                    val isActive = activeInsectId == insect.id
                    Surface(
                        onClick = { onTapInsect(insect.id) },
                        shape = RoundedCornerShape(28.dp),
                        color = Color.White.copy(alpha = 0.92f),
                        shadowElevation = 7.dp,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("insect_card_${insect.id.name.lowercase()}")
                            .border(3.dp, if (isActive) insect.accentColor else Color.White, RoundedCornerShape(28.dp)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                        ) {
                            AnimalCharacterView(
                                animalId = insect.id,
                                mood = if (isActive) CharacterMood.SOUND_PLAYING else CharacterMood.IDLE,
                                modifier = Modifier.weight(0.45f).fillMaxSize(),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(0.55f)) {
                                Text(
                                    text = insect.displayName(settings.languageMode),
                                    style = MaterialTheme.typography.headlineMedium.copy(color = insect.accentColor),
                                    maxLines = 1,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (settings.languageMode == LanguageMode.ENGLISH) insect.funFactEn else insect.funFactHi,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = WarmCocoa),
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = insect.cardBg,
                                ) {
                                    Text(
                                        text = if (settings.languageMode == LanguageMode.ENGLISH) insect.soundLabelEn else insect.soundLabelHi,
                                        style = MaterialTheme.typography.labelLarge.copy(color = insect.accentColor),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

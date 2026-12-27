package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NaturePeople
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ParentSettings
import com.example.model.AnimalCatalog
import com.example.model.AnimalCategory
import com.example.model.AnimalId
import com.example.model.AnimalInfo
import com.example.model.AppScreen
import com.example.model.LanguageMode
import com.example.ui.characters.AnimalCharacterView
import com.example.ui.components.BundledBackdropImage
import com.example.ui.components.RoundNavButton
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.KidPalette
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunnyOrange
import com.example.ui.theme.SunnyOrangeDark
import com.example.ui.theme.WarmCocoa

@Composable
fun HomeScreen(
    settings: ParentSettings,
    timeRemainingSeconds: Int?,
    onOpenAnimal: (AnimalId) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember { mutableStateOf(AnimalCategory.ALL) }
    val visibleAnimals = remember(selectedCategory) {
        if (selectedCategory == AnimalCategory.ALL) AnimalCatalog.all
        else AnimalCatalog.all.filter { it.category == selectedCategory }
    }

    val modeCards = remember(settings) {
        buildList {
            if (settings.talkingParrotEnabled && settings.voiceRepeatEnabled) {
                add(ModeCardData("Talking Parrot", "बोलने वाला तोता", Icons.Rounded.RecordVoiceOver, Color(0xFF22C55E), Color(0xFF15803D), AppScreen.TALKING_PARROT, "mode_parrot"))
            }
            if (settings.quizEnabled) {
                add(ModeCardData("Animal Quiz", "जानवर पहचानो", Icons.Rounded.Quiz, KidPalette.BerryPink, KidPalette.BerryShadow, AppScreen.QUIZ, "mode_quiz"))
            }
            if (settings.guessSoundEnabled) {
                add(ModeCardData("Guess Sound", "आवाज पहचानो", Icons.Rounded.VolumeUp, SunnyOrange, SunnyOrangeDark, AppScreen.GUESS_SOUND, "mode_guess"))
            }
            if (settings.friendsEnabled) {
                add(ModeCardData("Friends", "सभी दोस्त", Icons.Rounded.Groups, SkyBlue, SkyBlueDark, AppScreen.FRIENDS, "mode_friends"))
            }
            if (settings.insectWorldEnabled) {
                add(ModeCardData("Insect World", "कीड़े की दुनिया", Icons.Rounded.NaturePeople, KidPalette.GrapePurple, KidPalette.GrapeShadow, AppScreen.INSECT_WORLD, "mode_insects"))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFDFF4FF), CreamBackground, Color(0xFFE7F9DC))
                )
            ),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 840.dp)
                .align(Alignment.TopCenter),
        ) {
            // Top Bar: App Title + Stars + Timer + Parent Lock
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Animal Voice",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 27.sp,
                                color = WarmCocoa,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (settings.languageMode == LanguageMode.ENGLISH) {
                                "Tap, Swipe & Play!"
                            } else {
                                "खेलो • सुनो • बोलो • सीखो!"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = SunnyOrangeDark,
                                fontSize = 13.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                    if (timeRemainingSeconds != null) {
                        val m = timeRemainingSeconds / 60
                        val s = timeRemainingSeconds % 60
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            shadowElevation = 3.dp,
                            modifier = Modifier.padding(end = 6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = SkyBlueDark, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("%d:%02d".format(m, s), style = MaterialTheme.typography.labelMedium, color = WarmCocoa)
                            }
                        }
                    }
                    // Stars Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = KidPalette.SunshineGold,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .border(2.dp, Color.White, RoundedCornerShape(20.dp)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = "Stars", tint = Color(0xFF7C4A00), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = settings.starsEarned.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(color = WarmCocoa),
                            )
                        }
                    }
                    // Parent Control Lock Button (>= 48dp touch target)
                    RoundNavButton(
                        onClick = { onNavigate(AppScreen.PARENT_CONTROL) },
                        icon = Icons.Rounded.Lock,
                        contentDescription = "Parent Control",
                        containerColor = Color.White,
                        tint = WarmCocoa,
                        testTag = "parent_control_button",
                    )
                }
            }

            // Hero Friends 3D Banner
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .shadow(10.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .border(3.dp, Color.White, RoundedCornerShape(28.dp))
                        .testTag("hero_friends_banner")
                        .clickable {
                            if (settings.friendsEnabled) onNavigate(AppScreen.FRIENDS)
                            else onOpenAnimal(AnimalId.LION)
                        },
                ) {
                    BundledBackdropImage(
                        resId = R.drawable.img_hero_friends_1798353151348,
                        contentDescription = "Happy 3D jungle animal friends banner",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.55f))
                                )
                            ),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Fun Kids Game",
                                style = MaterialTheme.typography.titleLarge.copy(color = Color.White),
                            )
                            Text(
                                text = if (settings.languageMode == LanguageMode.ENGLISH) {
                                    "16 Animated Animals • Offline Sounds"
                                } else {
                                    "16 प्यारे जानवर • आवाज रिपीट गेम"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.92f)),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = SunnyOrange,
                            modifier = Modifier.border(2.dp, Color.White, CircleShape),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Play", style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
                            }
                        }
                    }
                }
            }

            // Activity Mode Cards Row
            if (modeCards.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        Text(
                            text = if (settings.languageMode == LanguageMode.ENGLISH) "Fun Activities" else "मजेदार खेल (Fun Modes)",
                            style = MaterialTheme.typography.headlineMedium.copy(color = WarmCocoa),
                            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(modeCards, key = { it.tag }) { card ->
                                ModeActivityCard(
                                    data = card,
                                    language = settings.languageMode,
                                    onClick = { onNavigate(card.screen) },
                                )
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 6.dp),
                    ) {
                        Text(
                            text = if (settings.languageMode == LanguageMode.ENGLISH) "Meet All Animals" else "सभी जानवर (Animals)",
                            style = MaterialTheme.typography.headlineMedium.copy(color = WarmCocoa),
                            modifier = Modifier.weight(1f),
                        )
                        if (settings.voiceRepeatEnabled && settings.micAllowedByParent) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFE0F8E9),
                                modifier = Modifier.border(1.5.dp, MeadowGreen, RoundedCornerShape(16.dp)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Icon(Icons.Rounded.Mic, contentDescription = null, tint = MeadowGreenDark, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("${settings.repeatCount}× Voice", style = MaterialTheme.typography.labelMedium, color = MeadowGreenDark)
                                }
                            }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AnimalCategory.entries) { cat ->
                            val isSelected = selectedCategory == cat
                            val label = when (settings.languageMode) {
                                LanguageMode.HINDI -> cat.labelHi
                                LanguageMode.ENGLISH -> cat.labelEn
                                LanguageMode.BOTH -> "${cat.labelEn} (${cat.labelHi})"
                            }
                            Surface(
                                onClick = { selectedCategory = cat },
                                shape = RoundedCornerShape(22.dp),
                                color = if (isSelected) SunnyOrange else Color.White,
                                shadowElevation = if (isSelected) 5.dp else 2.dp,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("filter_${cat.name.lowercase()}")
                                    .border(2.dp, if (isSelected) Color.White else Color(0xFFEDD9B7), RoundedCornerShape(22.dp)),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (isSelected) Color.White else WarmCocoa,
                                        ),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 16 Animated 3D Animal Cards!
            items(visibleAnimals, key = { it.id.name }) { animal ->
                AnimalGridCard(
                    animal = animal,
                    language = settings.languageMode,
                    onClick = { onOpenAnimal(animal.id) },
                )
            }
        }
    }
}

private data class ModeCardData(
    val titleEn: String,
    val titleHi: String,
    val icon: ImageVector,
    val topColor: Color,
    val bottomColor: Color,
    val screen: AppScreen,
    val tag: String,
)

@Composable
private fun ModeActivityCard(
    data: ModeCardData,
    language: LanguageMode,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp,
        modifier = Modifier
            .width(126.dp)
            .height(104.dp)
            .testTag(data.tag),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(data.topColor, data.bottomColor)))
                .border(2.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
                .padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
            ) {
                Icon(data.icon, contentDescription = data.titleEn, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (language == LanguageMode.HINDI) data.titleHi else data.titleEn,
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontSize = 13.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            if (language == LanguageMode.BOTH) {
                Text(
                    text = data.titleHi,
                    style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.9f), fontSize = 10.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AnimalGridCard(
    animal: AnimalInfo,
    language: LanguageMode,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(26.dp),
        color = animal.cardBg,
        shadowElevation = 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.88f)
            .testTag("animal_card_${animal.id.name.lowercase()}")
            .border(2.5.dp, Color.White, RoundedCornerShape(26.dp)),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.92f), animal.cardBg.copy(alpha = 0.65f))
                        )
                    ),
            ) {
                AnimalCharacterView(
                    animalId = animal.id,
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    interactive = false,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = when (language) {
                    LanguageMode.HINDI -> animal.nameHi
                    LanguageMode.ENGLISH -> animal.nameEn
                    LanguageMode.BOTH -> "${animal.nameEn} • ${animal.nameHi}"
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    color = WarmCocoa,
                    fontSize = 15.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = animal.accentColor.copy(alpha = 0.16f),
                modifier = Modifier.padding(top = 3.dp),
            ) {
                Text(
                    text = if (language == LanguageMode.ENGLISH) animal.soundLabelEn else animal.soundLabelHi,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = animal.accentColor,
                        fontSize = 11.sp,
                    ),
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
    }
}

package com.idris.aistudy

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FlashcardItem(
    val id: String,
    val deck: String,
    val front: String,
    val back: String,
    val tip: String,
    val status: String = "Review Later"
)

@Composable
fun FlashcardsScreen(
    profile: StudentProfile,
    palette: AppPalette = DarkPalette,
    onBack: () -> Unit = {}
) {
    val spec = rememberScreenSpec()
    val focusSub = profile.focusSubject.ifBlank { "Data Structures" }

    var cards by remember(focusSub) {
        mutableStateOf(
            listOf(
                FlashcardItem(
                    id = "fc1",
                    deck = focusSub,
                    front = "What does FIFO stand for in a standard Queue?",
                    back = "First-In, First-Out — the earliest enqueued item is dequeued first.",
                    tip = "Think of people waiting in a ticket line.",
                    status = "Got It"
                ),
                FlashcardItem(
                    id = "fc2",
                    deck = focusSub,
                    front = "Inorder Traversal of a Binary Search Tree (BST)",
                    back = "Visits Left subtree -> Root -> Right subtree, producing keys in sorted order.",
                    tip = "L-N-R gives ascending order for valid BSTs.",
                    status = "Review Later"
                ),
                FlashcardItem(
                    id = "fc3",
                    deck = "Algorithms",
                    front = "When is Binary Search applicable?",
                    back = "Only when the search space or array is sorted (or monotonic).",
                    tip = "Halves search range each step -> O(log n).",
                    status = "Need Practice"
                ),
                FlashcardItem(
                    id = "fc4",
                    deck = "DBMS",
                    front = "What is the goal of 3rd Normal Form (3NF)?",
                    back = "Eliminates transitive dependencies so non-key attributes depend only on the primary key.",
                    tip = "Reduces update anomalies across tables.",
                    status = "Review Later"
                )
            )
        )
    }

    var selectedDeck by remember { mutableStateOf("All") }
    val decks = listOf("All", focusSub, "Algorithms", "DBMS").distinct()

    val visibleCards = remember(cards, selectedDeck) {
        if (selectedDeck == "All") cards
        else cards.filter { it.deck.equals(selectedDeck, ignoreCase = true) }
    }

    var cardIndex by remember(selectedDeck, visibleCards.size) { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    val safeIndex = if (visibleCards.isEmpty()) 0 else cardIndex.coerceIn(0, visibleCards.lastIndex)
    val currentCard = visibleCards.getOrNull(safeIndex)

    fun rateCurrentCard(newStatus: String) {
        if (currentCard == null) return
        cards = cards.map { item ->
            if (item.id == currentCard.id) item.copy(status = newStatus) else item
        }
        isFlipped = false
        if (visibleCards.size > 1) {
            cardIndex = (safeIndex + 1) % visibleCards.size
        }
    }

    val gotItCount = cards.count { it.status == "Got It" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = spec.horizontalPad, vertical = spec.verticalPad),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Spacer(modifier = Modifier.height(6.dp))

            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = onBack,
                        border = BorderStroke(1.dp, palette.border),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = IconArrowLeft,
                            contentDescription = "Back",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Back", fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Flashcards",
                        fontSize = if (spec.isCompact) 18.sp else 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.accentSoft)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$gotItCount/${cards.size} Got It",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(spec.itemGap))

            // Deck Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                decks.forEach { deckName ->
                    val active = selectedDeck == deckName
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) palette.accent else palette.card)
                            .border(
                                1.dp,
                                if (active) palette.accent else palette.border,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                selectedDeck = deckName
                                isFlipped = false
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = deckName,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Color.White else palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spec.itemGap))

            if (currentCard != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Card ${safeIndex + 1} of ${visibleCards.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textSecondary
                    )
                    Text(
                        text = currentCard.status,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (currentCard.status) {
                            "Got It" -> palette.success
                            "Need Practice" -> palette.error
                            else -> palette.warning
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Animated Flippable Card
                AnimatedContent(
                    targetState = Pair(currentCard.id, isFlipped),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    label = "FlashcardFlip",
                    transitionSpec = {
                        (fadeIn(animationSpec = androidx.compose.animation.core.tween(220)) +
                            androidx.compose.animation.scaleIn(initialScale = 0.96f)) togetherWith
                            (fadeOut(animationSpec = androidx.compose.animation.core.tween(160)) +
                                androidx.compose.animation.scaleOut(targetScale = 0.96f)) using
                            SizeTransform(clip = false)
                    }
                ) { (_, flippedState) ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (flippedState) palette.cardElevated else palette.card)
                            .border(
                                1.5.dp,
                                if (flippedState) palette.accent else palette.border,
                                RoundedCornerShape(24.dp)
                            )
                            .clickable { isFlipped = !isFlipped }
                            .padding(if (spec.isCompact) 16.dp else 22.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (flippedState) "ANSWER" else "FRONT",
                                fontSize = 10.sp,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                            Text(
                                text = currentCard.deck,
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Text(
                                text = if (flippedState) currentCard.back else currentCard.front,
                                fontSize = if (spec.isCompact) 16.sp else 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Center,
                                lineHeight = 26.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Tip: ${currentCard.tip}",
                                fontSize = 12.sp,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 17.sp
                            )
                        }

                        Text(
                            text = if (flippedState) "Tap to show question" else "Tap card to reveal answer",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.accent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spec.itemGap))

                // Rating Row: Need Practice | Review Later | Got It
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RatingActionButton(
                        label = "Need Practice",
                        tint = palette.error,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = { rateCurrentCard("Need Practice") }
                    )
                    RatingActionButton(
                        label = "Review Later",
                        tint = palette.warning,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = { rateCurrentCard("Review Later") }
                    )
                    RatingActionButton(
                        label = "Got It",
                        tint = palette.success,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        onClick = { rateCurrentCard("Got It") }
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingActionButton(
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    palette: AppPalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    BouncyTap(modifier = modifier, onClick = onClick) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(tint.copy(alpha = 0.14f))
                .border(1.dp, tint.copy(alpha = 0.5f), RoundedCornerShape(13.dp))
                .padding(vertical = 10.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1
            )
        }
    }
}
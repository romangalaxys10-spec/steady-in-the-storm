package com.steadyinthestorm.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.steadyinthestorm.app.BuildConfig
import com.steadyinthestorm.app.ui.AdaptiveColumnGrid
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.InfoBox
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard

private data class Reference(
    val author: String,
    val work: String,
    val note: String
)

private val references = listOf(
    Reference(
        "Epictetus",
        "Enchiridion (The Handbook)",
        "Core distinction between what is in your control and what is not."
    ),
    Reference(
        "Marcus Aurelius",
        "Meditations",
        "Refusing to let another person's distorted narrative become your internal crisis."
    ),
    Reference(
        "Seneca",
        "Letters from a Stoic; On Anger",
        "Morning Premeditatio Malorum and the evening self-audit practice."
    ),
    Reference(
        "John M. Gottman & Nan Silver",
        "The Seven Principles for Making Marriage Work",
        "Research on physiological flooding, harsh startups, and stonewalling."
    ),
    Reference(
        "Bill Eddy",
        "BIFF: Quick Responses to High-Conflict People",
        "Brief, Informative, Friendly/Neutral, and Firm communication protocol."
    ),
    Reference(
        "Peter M. Gollwitzer (1999)",
        "Implementation Intentions, American Psychologist, 54(7), 493-503",
        "If-Then behavioral triggers that bypass willpower under stress."
    ),
    Reference(
        "Jerold J. Kreisman & Hal Straus",
        "I Hate You, Don't Leave Me",
        "Black-and-white splitting, push-pull cycles, and present-tense boundaries."
    ),
    Reference(
        "B. F. Skinner",
        "Science and Human Behavior",
        "Behavioral reinforcement and extinction bursts when old loops stop working."
    ),
    Reference(
        "Aaron T. Beck",
        "Cognitive Therapy and the Emotional Disorders",
        "Cognitive distortions including mind-reading and arbitrary inference."
    )
)

@Composable
fun ReferencesScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1080.dp)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            BibliographyCard()
            PrivacyCard()
            Text(
                text = "Steady in the Storm · Native Android edition ${BuildConfig.VERSION_NAME}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                color = LocalSteadyColors.current.textMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PrivacyCard() {
    val colors = LocalSteadyColors.current
    var showDetails by remember { mutableStateOf(false) }
    SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionLabel("On This Device")
            EditorialTitle("Privacy & data", size = 21.sp, lineHeight = 27.sp)
            Text(
                text = if (showDetails) "Hide details" else "Show details",
                modifier = Modifier
                    .clickable { showDetails = !showDetails }
                    .padding(vertical = 4.dp),
                color = colors.textMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (showDetails) {
                BodyText(
                    text = "Works fully offline when AI mode is off. Internet permission is used only for the AI features you turn on."
                )
                InfoBox(label = "No Account", text = "No sign-up. For cloud AI you add your own provider and API key.")
                InfoBox(
                    label = "Stored Locally",
                    text = "Chats, memories, insights, timers and API keys stay in the app's private storage on this phone."
                )
                InfoBox(
                    label = "AI Data Flow",
                    text = "With cloud AI on, your text and allowed memories go to the provider you chose. With AI off or on-device, nothing leaves the phone."
                )
                InfoBox(
                    label = "You Control the Data",
                    text = "Delete items in Coach, Memory or Daily Loop. Export your audit log first if you want a copy."
                )
                Text(
                    text = "Self-management guide, not a substitute for professional medical, legal or crisis support.",
                    color = colors.textMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@Composable
private fun BibliographyCard() {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SectionLabel("Sources & Foundations")
            EditorialTitle("Bibliography", size = 21.sp, lineHeight = 27.sp)

            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 620.dp) 2 else 1
                AdaptiveColumnGrid(items = references, columns = columns, spacing = 12.dp) { reference, itemModifier ->
                    SteadyCard(
                        modifier = itemModifier,
                        subtle = true,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Text(
                            text = reference.author,
                            color = colors.textPrimary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = reference.work,
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            fontStyle = FontStyle.Italic
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = reference.note,
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

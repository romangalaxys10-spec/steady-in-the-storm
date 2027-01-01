package com.steadyinthestorm.app.ui.screens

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            PrivacyCard()
            BibliographyCard()
            Text(
                text = "Steady in the Storm · Native Android edition 2.1.0",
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
    SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionLabel("On This Device")
            EditorialTitle("Private by Design", size = 21.sp, lineHeight = 27.sp)
            BodyText(
                text = "This is a native Android app. It works fully offline when AI mode is off. Because the app can also use AI, it has internet permission, which is used only for the AI features you turn on."
            )
            InfoBox(
                label = "No Account",
                text = "There is nothing to sign up for and nothing to log in to. Open the app and use the tools. For cloud AI you add your own provider and API key."
            )
            InfoBox(
                label = "Stored Locally",
                text = "Custom scripts, timers, rehearsals, audit entries, AI chat history, saved memories and insights are stored in the app's private storage on this device. API keys are stored there too, not sent anywhere else."
            )
            InfoBox(
                label = "AI Data Flow",
                text = "When AI mode is on, the text you enter, recent chat turns and memories allowed in the prompt are sent to the cloud provider you selected. When AI mode is off, or when you use an on-device model, no text leaves the phone."
            )
            InfoBox(
                label = "You Control the Data",
                text = "Delete individual memories, chats or insights in AI Coach and Memory. Clear saved Daily Loop data in the Daily Loop. Export your audit log as Markdown first if you want a copy."
            )
            Text(
                text = "This app is a self-management field guide, not a substitute for professional medical, legal, or crisis support.",
                color = colors.textMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                fontStyle = FontStyle.Italic
            )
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
                val twoColumns = maxWidth >= 620.dp
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    references.chunked(if (twoColumns) 2 else 1).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            rowItems.forEach { reference ->
                                SteadyCard(
                                    modifier = Modifier.weight(1f),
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
                            if (rowItems.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

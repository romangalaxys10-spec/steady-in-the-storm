package com.steadyinthestorm.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.steadyinthestorm.app.ui.AccordionCard
import com.steadyinthestorm.app.ui.ArchwayIllustration
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.HourglassIllustration
import com.steadyinthestorm.app.ui.InfoBox
import com.steadyinthestorm.app.ui.LighthouseIllustration
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SectionHeading
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard

private data class RuleInfo(
    val number: Int,
    val title: String,
    val body: String,
    val triggers: List<Pair<String, String>>,
    val illustration: String? = null
)

private val rules = listOf(
    RuleInfo(
        number = 1,
        title = "The Tone Gate",
        body = "Fulfill normal, practical requests calmly. The moment a request arrives wrapped in insults, blame-shifting, or silent-treatment punishment, stop. Do not reward hostility with extra service.",
        triggers = listOf(
            "If-Then Trigger" to "If a request arrives with insults, blame, or hostility, stop moving and count to 3 before speaking or acting.",
            "Physical Anchor" to "Drop your shoulders and keep your hands still. Do not reach for your wallet, phone, or keys.",
            "Practice Drill" to "Practice on micro-friction moments: \"I will do it, but we are not talking in that tone.\" If hostility stays, decline the task."
        ),
        illustration = "arch"
    ),
    RuleInfo(
        number = 2,
        title = "The One-Shot Fix",
        body = "Once you have handled the practical task (bought the item, arranged the taxi, solved the logistics), your responsibility is finished. Do not run back a second time or add extra gestures to buy back a smile.",
        triggers = listOf(
            "If-Then Trigger" to "Once the practical task is complete and anger continues, transition physically to another activity within 30 seconds.",
            "Physical Anchor" to "Use a closing ritual: set the item down, put your phone in your pocket, and move away to another room or task.",
            "Mental Cue" to "\"My part is done. Her mood is hers.\""
        )
    ),
    RuleInfo(
        number = 3,
        title = "The 24-Hour Freeze on Ultimatums",
        body = "Never negotiate breakups, moving out, or emergency money demands while either person is emotionally flooded. You do not have to choose between begging someone to stay and funding an impulsive exit.",
        triggers = listOf(
            "If-Then Trigger" to "If separation, moving out, or money demands arise mid-fight, say your pre-memorized freeze line once and refuse to open banking or booking apps until tomorrow.",
            "Physical Anchor" to "Place your phone face-down or leave the room. Calm silence after stating the freeze is what enforces it."
        ),
        illustration = "hourglass"
    ),
    RuleInfo(
        number = 4,
        title = "One Clarification, Zero JADE",
        body = "If accused of an invented motive (aggression, disgust, malice), state the truth once in a single plain sentence and stop. Arguing against a fictional story only keeps it alive.",
        triggers = listOf(
            "If-Then Trigger" to "If accused of a motive you never expressed, state one flat correction and immediately stop talking.",
            "Physical Anchor" to "Close your mouth and exhale slowly through your nose for 15 seconds. The urge to over-explain peaks and fades within those 15 seconds.",
            "Zero JADE Cue" to "Do not Justify, Argue, Defend, or Explain."
        )
    )
)

private val dynamics = listOf(
    "Physiological Flooding (Gottman)" to
        "When heart rate spikes in conflict, the nervous system enters fight-or-flight. Rational problem-solving is biologically offline until the person steps away and resets.",
    "Extinction Bursts (Skinner)" to
        "When you stop rewarding an old pattern like over-functioning during a blowup, the pushback temporarily intensifies before it subsides. Expecting it prevents you from folding.",
    "DARVO" to
        "Deny, Attack, and Reverse Victim and Offender. Calling your calm boundary \"aggressive\" shifts the spotlight off the original violation and puts your reaction on trial.",
    "Black-and-White Splitting (Kreisman & Straus)" to
        "Under emotional distress, a single perceived slight instantly erases hours or days of genuine care, flipping the partner from \"all good\" to \"all bad.\"",
    "Mind-Reading (Beck)" to
        "A cognitive distortion where a person treats their worst assumption about your internal thoughts as absolute fact and reacts to the invented story.",
    "Stonewalling (Gottman)" to
        "Using silent treatment, cold exclusion, or functional-only commands to punish rather than communicate. Chasing warmth rewards and reinforces the withdrawal."
)

@Composable
fun GuideScreen(modifier: Modifier = Modifier) {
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
            GuideHero()
            RulesSection()
            PsychologySection()
        }
    }
}

@Composable
private fun GuideHero() {
    val colors = LocalSteadyColors.current
    SteadyCard(contentPadding = PaddingValues(24.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 700.dp
            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HeroCopy()
                    }
                    Column(
                        modifier = Modifier.width(300.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LighthouseIllustration(Modifier.width(300.dp))
                        Spacer(Modifier.height(8.dp))
                        BodyText(
                            text = "A lighthouse does not argue with the tide; it holds its ground.",
                            color = colors.textMuted,
                            size = 12.sp,
                            lineHeight = 17.sp,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeroCopy()
                    LighthouseIllustration(
                        Modifier
                            .widthIn(max = 300.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                    BodyText(
                        text = "A lighthouse does not argue with the tide; it holds its ground.",
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.textMuted,
                        size = 12.sp,
                        lineHeight = 17.sp,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCopy() {
    val colors = LocalSteadyColors.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(50),
            color = colors.accentSoft
        ) {
            Text(
                text = "CORE PREMISE",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                color = colors.accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
        }
        EditorialTitle(
            text = "Care Is Not Appeasement",
            size = 29.sp,
            lineHeight = 35.sp
        )
        BodyText(
            text = "When a partner is prone to sudden emotional storms, your natural instinct is to fix the problem and reason your way back to peace. Yet logistical fixes rarely calm an emotional trigger. Over-functioning only exhausts you and teaches the dynamic that escalation commands your attention.",
            size = 15.sp,
            lineHeight = 23.sp
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = colors.bgSubtle,
            contentColor = colors.textPrimary,
            border = BorderStroke(1.dp, colors.borderMuted)
        ) {
            Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(colors.accent)
                )
                Text(
                    text = "Care is doing something decent because it aligns with your values. Appeasement is scrambling mid-storm just to make the tension stop. These four rules separate the two.",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
            }
        }
    }
}

@Composable
private fun RulesSection() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "The Four Core Rules",
            trailing = "Tap a rule to expand"
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val twoColumns = maxWidth >= 700.dp
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                rules.chunked(if (twoColumns) 2 else 1).forEach { rowRules ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        rowRules.forEach { rule ->
                            RuleCard(rule = rule, modifier = Modifier.weight(1f))
                        }
                        if (rowRules.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleCard(rule: RuleInfo, modifier: Modifier = Modifier) {
    AccordionCard(
        eyebrow = "Rule ${rule.number.toString().padStart(2, '0')}",
        title = rule.title,
        modifier = modifier,
        initiallyOpen = rule.number == 1
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
            when (rule.illustration) {
                "arch" -> ArchwayIllustration(
                    Modifier
                        .widthIn(max = 300.dp)
                        .align(Alignment.CenterHorizontally)
                )
                "hourglass" -> HourglassIllustration(
                    Modifier
                        .widthIn(max = 300.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
            BodyText(text = rule.body)
            rule.triggers.forEach { (label, text) ->
                InfoBox(label = label, text = text)
            }
        }
    }
}

@Composable
private fun PsychologySection() {
    AccordionCard(
        eyebrow = "Psychology Reference",
        title = "High-Conflict Dynamics Explained",
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val twoColumns = maxWidth >= 620.dp
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                dynamics.chunked(if (twoColumns) 2 else 1).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        rowItems.forEach { (title, description) ->
                            SteadyCard(
                                modifier = Modifier.weight(1f),
                                subtle = true,
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Text(
                                    text = title,
                                    color = LocalSteadyColors.current.textPrimary,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                BodyText(
                                    text = description,
                                    size = 13.sp,
                                    lineHeight = 20.sp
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

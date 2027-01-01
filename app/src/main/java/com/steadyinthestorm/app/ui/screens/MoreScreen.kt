package com.steadyinthestorm.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.steadyinthestorm.app.ui.LocalSteadyColors

const val MORE_MEMORY = "memory"
const val MORE_THERAPISTS = "therapists"
const val MORE_AI = "ai"
const val MORE_TOOLBOX = "toolbox"
const val MORE_BACKUP = "backup"
const val MORE_REFS = "refs"

private val moreTabs = listOf(
    MORE_MEMORY to "Memory",
    MORE_THERAPISTS to "Therapists",
    MORE_AI to "AI & Models",
    MORE_TOOLBOX to "Toolbox",
    MORE_BACKUP to "Backup",
    MORE_REFS to "References"
)

/**
 * Phone layout for the extra sections. The sidebar on large screens shows these as separate tabs.
 */
@Composable
fun MoreHubScreen(
    section: String,
    onSectionChange: (String) -> Unit,
    memoryContent: @Composable () -> Unit,
    therapistsContent: @Composable () -> Unit,
    aiContent: @Composable () -> Unit,
    toolboxContent: @Composable () -> Unit,
    backupContent: @Composable () -> Unit,
    refsContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            moreTabs.forEach { (id, label) ->
                val active = id == section
                Surface(
                    modifier = Modifier.clickable { onSectionChange(id) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) colors.accent else colors.bgSubtle,
                    contentColor = if (active) colors.onAccent else colors.textSecondary,
                    border = BorderStroke(1.dp, if (active) colors.accent else colors.borderMuted)
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (section) {
                MORE_MEMORY -> memoryContent()
                MORE_THERAPISTS -> therapistsContent()
                MORE_AI -> aiContent()
                MORE_TOOLBOX -> toolboxContent()
                MORE_BACKUP -> backupContent()
                else -> refsContent()
            }
        }
    }
}

package com.steadyinthestorm.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.juicyPress

const val MORE_HOME = "more_home"
const val MORE_MEMORY = "memory"
const val MORE_THERAPISTS = "therapists"
const val MORE_AI = "ai"
const val MORE_TOOLBOX = "toolbox"
const val MORE_BACKUP = "backup"
const val MORE_REFS = "refs"

private val moreTiles = listOf(
    Triple(MORE_AI, "AI & Models", Icons.Outlined.Tune),
    Triple(MORE_TOOLBOX, "Toolbox", Icons.Outlined.AutoAwesome),
    Triple(MORE_MEMORY, "Memory", Icons.Outlined.Memory),
    Triple(MORE_THERAPISTS, "Therapists", Icons.Outlined.Groups),
    Triple(MORE_BACKUP, "Backup", Icons.Outlined.CloudUpload),
    Triple(MORE_REFS, "References", Icons.Outlined.LibraryBooks)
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
    if (section == MORE_HOME) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Everything else",
                color = colors.textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Pick one tile.",
                color = colors.textMuted,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(4.dp))
            moreTiles.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { (id, label, icon) ->
                        MoreTile(
                            label = label,
                            icon = icon,
                            modifier = Modifier.weight(1f),
                            onClick = { onSectionChange(id) }
                        )
                    }
                }
            }
        }
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSectionChange(MORE_HOME) }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(10.dp),
            color = colors.bgSubtle
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "All tools",
                    modifier = Modifier.padding(start = 8.dp),
                    color = colors.accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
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

@Composable
private fun MoreTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = modifier
            .height(112.dp)
            .juicyPress(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = colors.bgElevated,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.borderMuted)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = label,
                color = colors.textPrimary,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2
            )
        }
    }
}

package com.lumenlabs.notes.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.lumenlabs.notes.R
import com.lumenlabs.notes.data.Note

@Composable
fun NoteCard(
    note: Note,
    checklistDone: Int = 0,
    checklistTotal: Int = 0,
    highlight: String = "",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkCard = note.color != 0 && Color(note.color).luminance() < 0.5f
    val cardColor = if (note.color == 0) MaterialTheme.colorScheme.surfaceVariant else Color(note.color)
    val onCard = if (isDarkCard || note.color == 0 && MaterialTheme.colorScheme.surfaceVariant.luminance() < 0.5f) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val pinRotation by animateFloatAsState(if (note.isPinned) 45f else 0f, label = "pinRotation")

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.title.ifBlank { stringResource(R.string.untitled) },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = onCard,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                if (note.isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = stringResource(R.string.unpin),
                        tint = onCard,
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(pinRotation)
                    )
                }
            }
            if (note.body.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                MarkdownText(
                    text = note.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = onCard.copy(alpha = 0.78f),
                    maxLines = 3,
                    highlight = highlight
                )
            }
            if (checklistTotal > 0) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "✓ $checklistDone/$checklistTotal",
                    style = MaterialTheme.typography.labelMedium,
                    color = onCard.copy(alpha = 0.7f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())
                    .format(Date(note.updatedAt)),
                style = MaterialTheme.typography.labelMedium,
                color = onCard.copy(alpha = 0.55f)
            )
            if (note.tags.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    note.tags.take(3).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .background(onCard.copy(alpha = 0.12f), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelMedium,
                                color = onCard.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

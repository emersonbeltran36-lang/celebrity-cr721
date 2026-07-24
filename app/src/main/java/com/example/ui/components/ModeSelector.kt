package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SiuuuSoundMode
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnDark

@Composable
fun ModeSelector(
    selectedMode: SiuuuSoundMode,
    onSelectMode: (SiuuuSoundMode) -> Unit,
    pitchMultiplier: Float,
    onPitchChange: (Float) -> Unit,
    vibrationEnabled: Boolean,
    onToggleVibration: (Boolean) -> Unit,
    flashEnabled: Boolean,
    onToggleFlash: (Boolean) -> Unit,
    soundEnabled: Boolean,
    onToggleSound: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(ObsidianCard)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "Modo de Grito",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = GoldPrimary,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        // Horizontal sound mode chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SiuuuSoundMode.values()) { mode ->
                val isSelected = mode == selectedMode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) GoldPrimary else Color(0xFF334155)
                        )
                        .clickable { onSelectMode(mode) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Column {
                        Text(
                            text = mode.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.Black else TextOnDark
                        )
                        Text(
                            text = mode.subtitle,
                            fontSize = 10.sp,
                            color = if (isSelected) Color(0xFF1E293B) else TextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Pitch slider
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = "Tono Pitch",
                tint = GoldPrimary,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Tono (Pitch): ${String.format("%.2f", pitchMultiplier)}x",
                fontSize = 12.sp,
                color = TextOnDark,
                modifier = Modifier.weight(1f)
            )
        }

        Slider(
            value = pitchMultiplier,
            onValueChange = onPitchChange,
            valueRange = 0.7f..1.5f,
            colors = SliderDefaults.colors(
                thumbColor = GoldPrimary,
                activeTrackColor = GoldPrimary,
                inactiveTrackColor = Color(0xFF334155)
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Toggles row (Vibration, Flash, Sound)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Sound Toggle
            IconButton(
                onClick = { onToggleSound(!soundEnabled) },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (soundEnabled) GoldPrimary.copy(alpha = 0.2f) else Color.Transparent)
                    .border(1.dp, if (soundEnabled) GoldPrimary else GlassBorder, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Sonido",
                    tint = if (soundEnabled) GoldPrimary else TextMuted
                )
            }

            // Vibration Toggle
            IconButton(
                onClick = { onToggleVibration(!vibrationEnabled) },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (vibrationEnabled) CrimsonAccent.copy(alpha = 0.2f) else Color.Transparent)
                    .border(1.dp, if (vibrationEnabled) CrimsonAccent else GlassBorder, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Vibration,
                    contentDescription = "Vibración",
                    tint = if (vibrationEnabled) CrimsonAccent else TextMuted
                )
            }

            // Flash Toggle
            IconButton(
                onClick = { onToggleFlash(!flashEnabled) },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (flashEnabled) GoldPrimary.copy(alpha = 0.2f) else Color.Transparent)
                    .border(1.dp, if (flashEnabled) GoldPrimary else GlassBorder, RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = "Flash Visual",
                    tint = if (flashEnabled) GoldPrimary else TextMuted
                )
            }
        }
    }
}

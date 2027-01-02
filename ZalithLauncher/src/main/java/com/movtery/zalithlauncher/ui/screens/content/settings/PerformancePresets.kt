package com.movtery.zalithlauncher.ui.screens.content.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.RendererSettings
import com.movtery.zalithlauncher.setting.enums.ResolutionRule
import com.movtery.zalithlauncher.ui.components.BackgroundCard

/** 性能预设。不修改内存分配与渲染器 */
private enum class PerformancePreset(
    val nameRes: Int,
    val resolution: Int,
    val sustained: Boolean,
    val maxRefreshRate: Boolean,
) {
    BATTERY_SAVER(R.string.preset_battery_saver, 60, true, false),
    BALANCED(R.string.preset_balanced, 85, false, false),
    PERFORMANCE(R.string.preset_performance, 70, false, true);

    fun isActive(): Boolean =
        RendererSettings.resolutionRule.state == ResolutionRule.PERCENTAGE &&
                RendererSettings.resolutionRatio.state == resolution &&
                RendererSettings.sustainedPerformance.state == sustained &&
                RendererSettings.requestMaxRefreshRate.state == maxRefreshRate

    fun apply() {
        RendererSettings.resolutionRule.save(ResolutionRule.PERCENTAGE)
        RendererSettings.resolutionRatio.save(resolution)
        RendererSettings.sustainedPerformance.save(sustained)
        RendererSettings.requestMaxRefreshRate.save(maxRefreshRate)
    }
}

@Composable
fun PerformancePresetsCard(modifier: Modifier = Modifier) {
    BackgroundCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.preset_title),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = stringResource(R.string.preset_summary),
                style = MaterialTheme.typography.labelSmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PerformancePreset.entries.forEach { preset ->
                    FilterChip(
                        selected = preset.isActive(),
                        onClick = { preset.apply() },
                        label = { Text(text = stringResource(preset.nameRes)) }
                    )
                }
            }
        }
    }
}

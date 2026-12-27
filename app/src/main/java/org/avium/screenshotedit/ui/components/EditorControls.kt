/*
 * Copyright (C) 2026 The AviumUI Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.avium.screenshotedit.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixOff
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.BorderColor
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TonalToggleButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.avium.screenshotedit.R
import org.avium.screenshotedit.model.EditorTool
import org.avium.screenshotedit.ui.theme.ScreenshotEditTheme
import kotlin.math.abs

internal val EditorColors = listOf(
    Color(0xFF00A7F7),
    Color(0xFFFF4D4D),
    Color(0xFFFFC107),
    Color(0xFF39B36E),
    Color(0xFF222222),
    Color.White
)

private val SheetExtraColors = listOf(
    Color(0xFFFF7043),
    Color(0xFFAB47BC),
    Color(0xFFEC407A),
    Color(0xFF26A69A),
    Color(0xFF5C6BC0),
    Color(0xFF78909C),
)

private data class CropAspectPreset(
    val ratio: Float?,
    val label: String?,
)

private val CropAspectPresets = listOf(
    CropAspectPreset(null, null),
    CropAspectPreset(1f, "1:1"),
    CropAspectPreset(4f / 3f, "4:3"),
    CropAspectPreset(16f / 9f, "16:9"),
    CropAspectPreset(3f / 4f, "3:4"),
)

private val StrokeSizePresets = listOf(10f, 22f, 40f)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun EditorTopBar(
    canUndo: Boolean,
    canRedo: Boolean,
    saving: Boolean,
    hasImage: Boolean = true,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onShare: () -> Unit,
    onDone: () -> Unit
) {
    val tonalColors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface
    )
    val roundShapes = IconButtonDefaults.shapes(
        shape = IconButtonDefaults.smallRoundShape,
        pressedShape = IconButtonDefaults.smallPressedShape
    )

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface,
        ),
        navigationIcon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(start = 12.dp)
            ) {
                FilledTonalIconButton(
                    onClick = onClose,
                    shapes = roundShapes,
                    colors = tonalColors,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
                if (hasImage) {
                    FilledTonalIconButton(
                        onClick = onDelete,
                        enabled = !saving,
                        shapes = roundShapes,
                        colors = tonalColors,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.cd_delete)
                        )
                    }
                }
            }
        },
        title = {
            if (hasImage) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onUndo,
                        enabled = canUndo && !saving,
                        shapes = roundShapes
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = stringResource(R.string.cd_undo)
                        )
                    }
                    IconButton(
                        onClick = onRedo,
                        enabled = canRedo && !saving,
                        shapes = roundShapes
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Redo,
                            contentDescription = stringResource(R.string.cd_redo)
                        )
                    }
                }
            }
        },
        actions = {
            if (hasImage) {
                FilledTonalIconButton(
                    onClick = onShare,
                    enabled = !saving,
                    shapes = roundShapes,
                    colors = tonalColors,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Button(
                    onClick = onDone,
                    enabled = !saving,
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.cd_done),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.save),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        maxLines = 1
                    )
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun EditorBottomBar(
    tool: EditorTool,
    color: Color,
    strokeWidth: Float,
    selectedCropAspect: Float? = null,
    onToolChange: (EditorTool) -> Unit,
    onColorChange: (Color) -> Unit,
    onWidthChange: (Float) -> Unit,
    onApplyCropAspect: ((Float?) -> Unit)? = null,
) {
    var showPaletteSheet by remember { mutableStateOf(false) }
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .displayCutoutPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val showSubControls = tool != EditorTool.Crop || onApplyCropAspect != null
        AnimatedVisibility(
            visible = showSubControls,
            enter = fadeIn(fastEffects),
            exit = fadeOut(fastEffects)
        ) {
            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceBright
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = tool,
                    transitionSpec = { fadeIn(fastEffects) togetherWith fadeOut(fastEffects) },
                    label = "toolSubControls"
                ) { activeTool ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (activeTool) {
                            EditorTool.Crop -> {
                                if (onApplyCropAspect != null) {
                                    CropAspectPresetBar(
                                        selectedRatio = selectedCropAspect,
                                        onSelectRatio = onApplyCropAspect
                                    )
                                }
                            }
                            else -> {
                                if (activeTool != EditorTool.Mosaic && activeTool != EditorTool.Eraser) {
                                    ColorStrip(
                                        color = color,
                                        onColorChange = onColorChange,
                                        onOpenPalette = { showPaletteSheet = true }
                                    )
                                }
                                if (activeTool != EditorTool.Text) {
                                    StrokeWidthControls(
                                        strokeWidth = strokeWidth,
                                        onWidthChange = onWidthChange
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val toggleColors = IconButtonDefaults.filledTonalIconToggleButtonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            checkedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            checkedContentColor = MaterialTheme.colorScheme.onSurface
        )
        val toggleShapes = IconButtonDefaults.toggleableShapes()

        HorizontalFloatingToolbar(
            expanded = true,
            colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showPaletteSheet = true },
                    shapes = IconButtonDefaults.shapes(
                        shape = IconButtonDefaults.smallRoundShape,
                        pressedShape = IconButtonDefaults.smallPressedShape
                    ),
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                shape = CircleShape
                            )
                    )
                }

                ToolToggleButton(
                    icon = Icons.Rounded.Crop,
                    label = stringResource(R.string.tool_crop),
                    checked = tool == EditorTool.Crop,
                    shapes = toggleShapes,
                    colors = toggleColors,
                    onClick = { onToolChange(EditorTool.Crop) }
                )
                ToolToggleButton(
                    icon = Icons.Rounded.Draw,
                    label = stringResource(R.string.tool_pen),
                    checked = tool == EditorTool.Pen,
                    shapes = toggleShapes,
                    colors = toggleColors,
                    onClick = { onToolChange(EditorTool.Pen) }
                )
                ToolToggleButton(
                    icon = Icons.Rounded.BorderColor,
                    label = stringResource(R.string.tool_highlighter),
                    checked = tool == EditorTool.Highlighter,
                    shapes = toggleShapes,
                    colors = toggleColors,
                    onClick = { onToolChange(EditorTool.Highlighter) }
                )
                ToolToggleButton(
                    icon = Icons.Rounded.BlurOn,
                    label = stringResource(R.string.tool_mosaic),
                    checked = tool == EditorTool.Mosaic,
                    shapes = toggleShapes,
                    colors = toggleColors,
                    onClick = { onToolChange(EditorTool.Mosaic) }
                )
                ToolToggleButton(
                    icon = Icons.Rounded.AutoFixOff,
                    label = stringResource(R.string.tool_eraser),
                    checked = tool == EditorTool.Eraser,
                    shapes = toggleShapes,
                    colors = toggleColors,
                    onClick = { onToolChange(EditorTool.Eraser) }
                )
                ToolToggleButton(
                    icon = Icons.Rounded.TextFields,
                    label = stringResource(R.string.tool_text),
                    checked = tool == EditorTool.Text,
                    shapes = toggleShapes,
                    colors = toggleColors,
                    onClick = { onToolChange(EditorTool.Text) }
                )
            }
        }
    }

    if (showPaletteSheet) {
        ColorPaletteBottomSheet(
            selectedColor = color,
            strokeWidth = strokeWidth,
            showStrokeSlider = tool != EditorTool.Crop && tool != EditorTool.Text,
            onColorChange = onColorChange,
            onWidthChange = onWidthChange,
            onDismiss = { showPaletteSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ToolToggleButton(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    shapes: IconToggleButtonShapes,
    colors: IconToggleButtonColors,
    onClick: () -> Unit
) {
    FilledTonalIconToggleButton(
        checked = checked,
        onCheckedChange = { onClick() },
        shapes = shapes,
        colors = colors
    ) {
        Icon(icon, contentDescription = label)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CropAspectPresetBar(
    selectedRatio: Float?,
    onSelectRatio: (Float?) -> Unit
) {
    val toggleColors = ToggleButtonDefaults.tonalToggleButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CropAspectPresets.forEachIndexed { index, preset ->
            val isSelected = when {
                preset.ratio == null -> selectedRatio == null
                selectedRatio == null -> false
                else -> abs(preset.ratio - selectedRatio) < 0.01f
            }
            val shapes = when (index) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                CropAspectPresets.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            TonalToggleButton(
                checked = isSelected,
                onCheckedChange = { onSelectRatio(preset.ratio) },
                shapes = shapes,
                colors = toggleColors,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
            ) {
                if (preset.label == null) {
                    Icon(
                        imageVector = Icons.Rounded.CropFree,
                        contentDescription = stringResource(R.string.tool_crop),
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StrokeWidthControls(
    strokeWidth: Float,
    onWidthChange: (Float) -> Unit
) {
    val toggleColors = ToggleButtonDefaults.tonalToggleButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StrokeSizePresets.forEachIndexed { index, presetWidth ->
                val isSelected = abs(strokeWidth - presetWidth) <= 5f
                val shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    StrokeSizePresets.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                }
                val dotSize = when (index) {
                    0 -> 6.dp
                    1 -> 10.dp
                    else -> 14.dp
                }
                TonalToggleButton(
                    checked = isSelected,
                    onCheckedChange = { onWidthChange(presetWidth) },
                    shapes = shapes,
                    colors = toggleColors,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                    )
                }
            }
        }

        Slider(
            value = strokeWidth,
            onValueChange = onWidthChange,
            valueRange = 4f..64f,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColorStrip(
    color: Color,
    onColorChange: (Color) -> Unit,
    onOpenPalette: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorColors.forEach { item ->
                ColorSwatchButton(
                    swatch = item,
                    selected = item.toArgb() == color.toArgb(),
                    onClick = { onColorChange(item) }
                )
            }
        }
        FilledTonalIconButton(
            onClick = onOpenPalette,
            shapes = IconButtonDefaults.shapes(
                shape = IconButtonDefaults.smallRoundShape,
                pressedShape = IconButtonDefaults.smallPressedShape
            ),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = stringResource(R.string.tool_color),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ColorSwatchButton(
    swatch: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(swatch)
            .border(
                border = BorderStroke(
                    width = if (selected) 3.dp else 1.dp,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                ),
                shape = CircleShape
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColorPaletteBottomSheet(
    selectedColor: Color,
    strokeWidth: Float,
    showStrokeSlider: Boolean,
    onColorChange: (Color) -> Unit,
    onWidthChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val allColors = remember(colorScheme) {
        (EditorColors + listOf(
            colorScheme.primary,
            colorScheme.secondary,
            colorScheme.tertiary
        ) + SheetExtraColors).distinctBy { it.toArgb() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.tool_color),
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface
            )

            allColors.chunked(6).forEach { rowColors ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                ) {
                    rowColors.forEach { swatch ->
                        ColorSwatchButton(
                            swatch = swatch,
                            selected = swatch.toArgb() == selectedColor.toArgb(),
                            onClick = { onColorChange(swatch) }
                        )
                    }
                }
            }

            if (showStrokeSlider) {
                StrokeWidthControls(
                    strokeWidth = strokeWidth,
                    onWidthChange = onWidthChange
                )
            }

            Button(
                onClick = onDismiss,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.cd_done))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ImportState(error: String?, onPick: () -> Unit) {
    val badgeShape = MaterialShapes.Cookie9Sided.toShape()
    ElevatedCard(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceBright
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(badgeShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Image,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(42.dp)
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.import_title),
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.import_subtitle),
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onPick,
                shapes = ButtonDefaults.shapes(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
            ) {
                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.pick_image),
                    style = MaterialTheme.typography.labelLargeEmphasized
                )
            }
            if (error != null) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun LoadingState() {
    ElevatedCard(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ContainedLoadingIndicator()
            Text(
                text = stringResource(R.string.loading_image),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SavingOverlay(visible: Boolean) {
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(fastEffects),
        exit = fadeOut(fastEffects),
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.36f)),
            contentAlignment = Alignment.Center
        ) {
            ElevatedCard(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier.padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ContainedLoadingIndicator()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ImportPreview() {
    ScreenshotEditTheme {
        ImportState(error = null, onPick = {})
    }
}

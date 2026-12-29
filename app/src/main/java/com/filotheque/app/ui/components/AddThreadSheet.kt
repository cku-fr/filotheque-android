package com.filotheque.app.ui.components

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.filotheque.app.data.local.entity.ThreadEntity
import com.filotheque.app.domain.color.ColorUtils
import com.filotheque.app.ui.theme.FilothequeTheme
import com.filotheque.app.ui.theme.TextPrimary
import com.filotheque.app.ui.theme.withTabularNumbers
import kotlin.math.abs
import kotlin.math.roundToInt

enum class AddThreadTab(val label: String) {
    CODES("DMC / Anchor"),
    PHOTO("Par photo"),
    CUSTOM("Marque tierce")
}

private data class HslColor(val h: Float, val s: Float, val l: Float)

private fun rgbToHsl(r: Int, g: Int, b: Int): HslColor {
    val rf = r / 255f
    val gf = g / 255f
    val bf = b / 255f
    val max = maxOf(rf, gf, bf)
    val min = minOf(rf, gf, bf)
    val d = max - min
    val l = (max + min) / 2f
    val s = if (d == 0f) 0f else d / (1f - abs(2f * l - 1f))
    val h = when {
        d == 0f -> 0f
        max == rf -> 60f * (((gf - bf) / d) % 6f)
        max == gf -> 60f * (((bf - rf) / d) + 2f)
        else -> 60f * (((rf - gf) / d) + 4f)
    }.let { if (it < 0f) it + 360f else it }
    return HslColor(h, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
}

private fun hslToHex(h: Float, s: Float, l: Float): String {
    val c = (1f - abs(2f * l - 1f)) * s
    val hPrime = ((h % 360f) + 360f) % 360f / 60f
    val x = c * (1f - abs(hPrime % 2f - 1f))
    val (r1, g1, b1) = when {
        hPrime < 1f -> Triple(c, x, 0f)
        hPrime < 2f -> Triple(x, c, 0f)
        hPrime < 3f -> Triple(0f, c, x)
        hPrime < 4f -> Triple(0f, x, c)
        hPrime < 5f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    val m = l - c / 2f
    val r = ((r1 + m).coerceIn(0f, 1f) * 255f).roundToInt()
    val g = ((g1 + m).coerceIn(0f, 1f) * 255f).roundToInt()
    val b = ((b1 + m).coerceIn(0f, 1f) * 255f).roundToInt()
    return String.format("#%02X%02X%02X", r, g, b)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddThreadSheet(
    allThreads: List<ThreadEntity>,
    closestDmc: ThreadEntity?,
    initialTab: AddThreadTab = AddThreadTab.CODES,
    initialBrandId: String = "DMC",
    onColorChanged: (String) -> Unit,
    onBatchSubmit: (brandId: String, rawCodes: String) -> Unit,
    onPhotoThreadSelected: (ThreadEntity) -> Unit,
    onCustomSave: (brand: String, code: String, name: String, hex: String, isGlitter: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableStateOf(initialTab) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Ajouter un fil",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(10.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AddThreadTab.entries.forEachIndexed { index, tab ->
                    SegmentedButton(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = AddThreadTab.entries.size
                        ),
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (activeTab) {
                AddThreadTab.CODES -> {
                    BatchCodesContent(
                        initialBrandId = initialBrandId,
                        onSubmit = { brandId, rawCodes ->
                            onBatchSubmit(brandId, rawCodes)
                            onDismiss()
                        }
                    )
                }

                AddThreadTab.PHOTO -> {
                    PhotoColorPickerContent(
                        allThreads = allThreads,
                        pickColorOnly = false,
                        onDismiss = onDismiss,
                        onThreadSelected = onPhotoThreadSelected
                    )
                }

                AddThreadTab.CUSTOM -> {
                    CustomThreadContent(
                        allThreads = allThreads,
                        closestDmc = closestDmc,
                        onColorChanged = onColorChanged,
                        onSave = { brand, code, name, hex, isGlitter ->
                            onCustomSave(brand, code, name, hex, isGlitter)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BatchCodesContent(
    initialBrandId: String,
    onSubmit: (brandId: String, rawCodes: String) -> Unit
) {
    var selectedBrand by remember { mutableStateOf(if (initialBrandId == "ANCHOR") "ANCHOR" else "DMC") }
    var rawCodes by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Tapez un ou plusieurs codes séparés par des virgules ou espaces pour ajouter +1 échevette à chacun (y compris les fils spéciaux E334, C310, S321…).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedBrand == "DMC",
                onClick = { selectedBrand = "DMC" },
                label = { Text("DMC") }
            )
            FilterChip(
                selected = selectedBrand == "ANCHOR",
                onClick = { selectedBrand = "ANCHOR" },
                label = { Text("Anchor") }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = rawCodes,
            onValueChange = { rawCodes = it },
            label = { Text("Codes des fils") },
            placeholder = { Text("Ex : 310, 666, E334, B5200") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                if (rawCodes.isNotBlank()) {
                    onSubmit(selectedBrand, rawCodes)
                }
            },
            enabled = rawCodes.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Ajouter à l'inventaire")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCustomThreadSheet(
    thread: ThreadEntity,
    allThreads: List<ThreadEntity>,
    closestDmc: ThreadEntity?,
    onColorChanged: (String) -> Unit,
    onSave: (brand: String, code: String, name: String, hex: String, isGlitter: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Modifier le fil personnalisé",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(14.dp))

            CustomThreadContent(
                allThreads = allThreads,
                closestDmc = closestDmc,
                initialBrand = thread.brandName,
                initialCode = thread.code,
                initialName = thread.name,
                initialHex = thread.hexColor,
                initialIsGlitter = thread.isGlitter,
                submitLabel = "Enregistrer les modifications",
                onColorChanged = onColorChanged,
                onSave = { brand, code, name, hex, isGlitter ->
                    onSave(brand, code, name, hex, isGlitter)
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun CustomThreadContent(
    allThreads: List<ThreadEntity>,
    closestDmc: ThreadEntity?,
    initialBrand: String = "",
    initialCode: String = "",
    initialName: String = "",
    initialHex: String = "#7B9E87",
    initialIsGlitter: Boolean = false,
    submitLabel: String = "Enregistrer dans l'inventaire",
    onColorChanged: (String) -> Unit,
    onSave: (brand: String, code: String, name: String, hex: String, isGlitter: Boolean) -> Unit
) {
    val extColors = FilothequeTheme.colors
    var brand by remember(initialBrand) { mutableStateOf(initialBrand) }
    var code by remember(initialCode) { mutableStateOf(initialCode) }
    var name by remember(initialName) { mutableStateOf(initialName) }
    var isGlitter by remember(initialIsGlitter) { mutableStateOf(initialIsGlitter) }
    var showPhotoPicker by remember { mutableStateOf(false) }

    val initialHsl = remember(initialHex) {
        val rgb = ColorUtils.parseHex(initialHex)
        rgbToHsl(rgb.r, rgb.g, rgb.b)
    }
    var hue by remember(initialHex) { mutableFloatStateOf(initialHsl.h) }
    var saturation by remember(initialHex) { mutableFloatStateOf(initialHsl.s) }
    var lightness by remember(initialHex) { mutableFloatStateOf(initialHsl.l) }

    val hex = remember(hue, saturation, lightness) {
        hslToHex(hue, saturation, lightness)
    }

    LaunchedEffect(hex) {
        onColorChanged(hex)
    }

    val previewColor = parseComposeColor(hex)
    val onPreviewColor = if (ColorUtils.isLightColor(hex)) TextPrimary else Color.White

    val presets = listOf(
        "#C04843", "#D98FA0", "#D98245", "#E0C258",
        "#6B966E", "#5D84A8", "#8C6FA3", "#8F684A", "#EFEAE0", "#231F1D"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(previewColor)
                .border(1.dp, extColors.swatchBorder, RoundedCornerShape(14.dp))
        ) {
            if (isGlitter) {
                GlitterOverlay(isLightBackground = ColorUtils.isLightColor(hex))
            }
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${brand.ifBlank { "Marque" }} · $hex",
                    style = MaterialTheme.typography.titleSmall.withTabularNumbers(),
                    color = onPreviewColor,
                    fontWeight = FontWeight.Bold
                )
                if (isGlitter) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Pailleté",
                        tint = onPreviewColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (closestDmc != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(parseComposeColor(closestDmc.hexColor))
                            .border(0.8.dp, extColors.swatchBorder, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Teinte DMC la plus proche : ${closestDmc.code} (${closestDmc.name})",
                        style = MaterialTheme.typography.bodySmall.withTabularNumbers(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = { showPhotoPicker = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Pipette depuis une photo")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Nuances rapides",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(presets) { presetHex ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = "Choisir la teinte $presetHex" }
                        .clickable {
                            val rgb = ColorUtils.parseHex(presetHex)
                            val hsl = rgbToHsl(rgb.r, rgb.g, rgb.b)
                            hue = hsl.h
                            saturation = hsl.s
                            lightness = hsl.l
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(parseComposeColor(presetHex))
                            .border(1.dp, extColors.swatchBorder, CircleShape)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Intuitive Hue bar + slider
        Text(
            text = "Teinte (${hue.roundToInt()}°)",
            style = MaterialTheme.typography.bodySmall.withTabularNumbers(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Red,
                            Color.Yellow,
                            Color.Green,
                            Color.Cyan,
                            Color.Blue,
                            Color.Magenta,
                            Color.Red
                        )
                    )
                )
        )
        Slider(
            value = hue,
            onValueChange = { hue = it },
            valueRange = 0f..360f,
            colors = SliderDefaults.colors(
                thumbColor = parseComposeColor(hslToHex(hue, 0.85f, 0.5f)),
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent
            )
        )

        Text(
            text = "Saturation (${(saturation * 100).roundToInt()} %)",
            style = MaterialTheme.typography.bodySmall.withTabularNumbers(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
            value = saturation,
            onValueChange = { saturation = it },
            valueRange = 0f..1f
        )

        Text(
            text = "Luminosité (${(lightness * 100).roundToInt()} %)",
            style = MaterialTheme.typography.bodySmall.withTabularNumbers(),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
            value = lightness,
            onValueChange = { lightness = it },
            valueRange = 0f..1f
        )

        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("Marque") },
                placeholder = { Text("Action, Sostrene…") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("Code") },
                placeholder = { Text("ACT-12") },
                modifier = Modifier.weight(0.7f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nom de la couleur") },
            placeholder = { Text("Menthe douce") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text("Fil à paillettes", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            Switch(
                checked = isGlitter,
                onCheckedChange = { isGlitter = it }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = {
                onSave(
                    brand.ifBlank { "Perso" },
                    code.ifBlank { "01" },
                    name.ifBlank { "Couleur perso" },
                    hex,
                    isGlitter
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(submitLabel)
        }
    }

    if (showPhotoPicker) {
        PhotoColorPickerSheet(
            allThreads = allThreads,
            pickColorOnly = true,
            onDismiss = { showPhotoPicker = false },
            onColorPicked = { pickedHex ->
                val rgb = ColorUtils.parseHex(pickedHex)
                val hsl = rgbToHsl(rgb.r, rgb.g, rgb.b)
                hue = hsl.h
                saturation = hsl.s
                lightness = hsl.l
            }
        )
    }
}

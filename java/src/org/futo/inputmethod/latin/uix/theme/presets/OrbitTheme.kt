package org.futo.inputmethod.latin.uix.theme.presets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.theme.ThemeOption

// Matte Bauhaus Nothing Theme Palette
val OrbitMatteYellow = Color(0xFFE2B438)
val OrbitMatteBlue = Color(0xFF2A5288)
val OrbitMatteRed = Color(0xFFC23636)
val OrbitMatteWhite = Color(0xFFEAE6E1)
val OrbitMatteDark = Color(0xFF1C1D20)
val OrbitBlack = Color(0xFF000000)

private val orbitColorScheme = darkColorScheme(
    primary = OrbitMatteRed,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = OrbitMatteDark,
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = OrbitMatteBlue,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = OrbitMatteDark,
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = OrbitMatteYellow,
    onTertiary = Color(0xFF121212),
    background = OrbitBlack,
    onBackground = Color(0xFFFFFFFF),
    surface = OrbitBlack,
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = OrbitMatteDark,
    onSurfaceVariant = Color(0xFFFFFFFF),
    outline = OrbitMatteYellow,
    outlineVariant = Color(0xFF2B2D31)
)

val OrbitTheme = ThemeOption(
    dynamic = false,
    key = "OrbitTheme",
    name = R.string.theme_orbit,
    available = { true }
) {
    orbitColorScheme
}


// Matching light companion for the Orbit palette. This changes the settings/UI
// surfaces only; the existing keyboard key rendering remains untouched.
private val orbitLightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = OrbitMatteRed,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF4DAD5),
    onPrimaryContainer = Color(0xFF35100D),
    secondary = OrbitMatteBlue,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE7F4),
    onSecondaryContainer = Color(0xFF10243C),
    tertiary = Color(0xFF9A7419),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF5F2EA),
    onBackground = Color(0xFF202124),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF202124),
    surfaceVariant = Color(0xFFE9E4DA),
    onSurfaceVariant = Color(0xFF45413A),
    outline = Color(0xFF8A8174),
    outlineVariant = Color(0xFFD5CEC2)
)

val OrbitLightTheme = ThemeOption(
    dynamic = false,
    key = "OrbitLightTheme",
    name = R.string.theme_orbit_light,
    available = { true }
) {
    orbitLightColorScheme
}

@Composable
fun OrbitPreviewKeyboard() {
    val yellow = OrbitMatteYellow
    val blue = OrbitMatteBlue
    val dark = OrbitMatteDark
    val white = OrbitMatteWhite
    val red = OrbitMatteRed

    val row1 = listOf(yellow, blue, dark, white, red, blue, white, red, yellow, dark)
    val row2 = listOf(white, red, blue, dark, yellow, white, red, blue, dark)
    val row3 = listOf(yellow, dark, yellow, white, red, blue, dark, yellow, white)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Row 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterHorizontally)
        ) {
            row1.forEach { color ->
                Surface(
                    modifier = Modifier.weight(1f).height(10.dp),
                    color = color,
                    shape = RoundedCornerShape(2.dp)
                ) {}
            }
        }
        // Row 2
        Row(
            modifier = Modifier.fillMaxWidth(0.92f),
            horizontalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterHorizontally)
        ) {
            row2.forEach { color ->
                Surface(
                    modifier = Modifier.weight(1f).height(10.dp),
                    color = color,
                    shape = RoundedCornerShape(2.dp)
                ) {}
            }
        }
        // Row 3
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterHorizontally)
        ) {
            row3.forEach { color ->
                Surface(
                    modifier = Modifier.weight(1f).height(10.dp),
                    color = color,
                    shape = RoundedCornerShape(2.dp)
                ) {}
            }
        }
        // Row 4
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterHorizontally)
        ) {
            Surface(modifier = Modifier.weight(1.2f).height(10.dp), color = red, shape = RoundedCornerShape(2.dp)) {}
            Surface(modifier = Modifier.weight(0.9f).height(10.dp), color = blue, shape = RoundedCornerShape(2.dp)) {}
            Surface(modifier = Modifier.weight(0.9f).height(10.dp), color = dark, shape = RoundedCornerShape(2.dp)) {}
            Surface(modifier = Modifier.weight(3.5f).height(10.dp), color = dark, shape = RoundedCornerShape(2.dp)) {}
            Surface(modifier = Modifier.weight(0.9f).height(10.dp), color = white, shape = RoundedCornerShape(2.dp)) {}
            Surface(modifier = Modifier.weight(1.2f).height(10.dp), color = red, shape = RoundedCornerShape(2.dp)) {}
        }
    }
}

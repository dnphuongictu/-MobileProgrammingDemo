package vn.ictu.mobile.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.ictu.mobile.ui.theme.*

@Composable
fun DemoHeader(title: String, subtitle: String, meta: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, color = TextPrimary, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = TextSecondary, fontSize = 16.sp, lineHeight = 22.sp)
        if (meta != null) Text(meta, color = BrandBlueDark, fontSize = 14.sp)
    }
}

@Composable
fun DemoCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PanelBackground),
        border = CardDefaults.outlinedCardBorder(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content) }
}

@Composable
fun StatusPanel(text: String, kind: StatusKind = StatusKind.Info, modifier: Modifier = Modifier) {
    val pair = when (kind) {
        StatusKind.Info -> Color(0xFFE5F0FF) to Color(0xFF12549A)
        StatusKind.Success -> SuccessBackground to SuccessText
        StatusKind.Warning -> WarningBackground to WarningText
        StatusKind.Error -> ErrorBackground to ErrorText
    }
    Surface(modifier.fillMaxWidth(), color = pair.first, shape = RoundedCornerShape(14.dp)) {
        Text(text, Modifier.padding(16.dp), color = pair.second, fontWeight = FontWeight.Medium)
    }
}

enum class StatusKind { Info, Success, Warning, Error }

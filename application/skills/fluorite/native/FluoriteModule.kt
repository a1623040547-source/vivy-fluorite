package app.vivy.android

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import org.json.JSONObject

internal class FluoriteModule : SkillModule, SkillPages {
    override val id = "fluorite"
    override val actions = setOf("palette")
    override val routes = setOf("stage")

    private fun contrast(foreground: Int, background: Int): Double {
        val a = android.graphics.Color.luminance(foreground) + .05
        val b = android.graphics.Color.luminance(background) + .05
        return maxOf(a,b) / minOf(a,b)
    }

    override fun execute(guide: SkillGuide, request: JSONObject) {
        if (request.optString("action") != "palette") return guide.fail("unavailable")
        val style = DialogStyle.current(guide.host)
        fun hex(value: Int) = String.format(Locale.ROOT, "#%06X", value and 0xffffff)
        val data = JSONObject()
            .put("ink", hex(style.ink)).put("paper", hex(style.surface))
            .put("accent", hex(style.accent))
            .put("contrast", contrast(style.ink, style.surface))
            .put("accentContrast", contrast(style.accent, style.surface))
        guide.finish(JSONObject().put("ok", true).put("data", data))
    }

    @Composable
    override fun Page(host: Main, route: String, zh: Boolean, open: (String) -> Unit) {
        val style = remember(host) { DialogStyle.current(host) }
        val paper = Color(style.surface)
        fun t(en: String, cn: String) = if (zh) cn else en
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            var forward by remember { mutableStateOf(false) }
            val phase by animateFloatAsState(if (forward) 1f else 0f, tween(760), label = "Fluorite")
            val tap = t("Tap to send a pulse of light", "轻触，让光沿声波散开")
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(paper)
                .clickable(role = Role.Button, onClickLabel = tap) { forward = !forward }
                .padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                FluoriteStage(Modifier.fillMaxWidth().aspectRatio(2.1f), phase)
                Text(tap, color = Color(style.accent), fontSize = 15.sp, lineHeight = 22.sp)
            }
            Spacer(Modifier.height(24.dp))
            Text("Sing my pleasure", color = Color(style.ink), fontSize = 25.sp,
                lineHeight = 34.sp, fontWeight = FontWeight.Medium)
            Text(t("Two beams meet in a V.", "两束光交汇成 V。"),
                color = Color(style.ink), fontSize = 16.sp, lineHeight = 26.sp)
            Spacer(Modifier.height(28.dp))
            Text(t("Dialog contrast", "对话框配色对比度"), Modifier.fillMaxWidth(),
                color = Color(style.ink), fontSize = 14.sp, lineHeight = 22.sp)
            Spacer(Modifier.height(8.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(paper)) {
                for ((label, fg) in listOf(t("Body text", "正文") to style.ink,
                    t("Action", "操作") to style.accent)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f), color = Color(fg), fontSize = 16.sp)
                        Text(String.format(Locale.ROOT, "%.2f : 1", contrast(fg, style.surface)),
                            color = Color(fg), fontWeight = FontWeight.Medium, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

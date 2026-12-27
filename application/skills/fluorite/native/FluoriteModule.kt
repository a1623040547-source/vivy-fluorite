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
        fun t(en: String, cn: String) = if (zh) cn else en
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Sing My Pleasure", Modifier.fillMaxWidth(), color=androidx.compose.material3.MaterialTheme.colorScheme.onSurface, fontSize=30.sp,
                lineHeight=38.sp, letterSpacing=(-.7).sp, fontWeight=FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(t("A stage light opens each new chat. Once you send a message, the portrait gives way to your words.",
                "新会话亮起舞台光。发出第一句话，肖像退场，留给文字一片深蓝。"),
                Modifier.fillMaxWidth(), color=Color(0xff4c627b), fontSize=16.sp, lineHeight=25.sp)
            Spacer(Modifier.height(22.dp))
            var forward by remember { mutableStateOf(false) }
            val phase by animateFloatAsState(if (forward) 1f else 0f, tween(760), label = "Fluorite")
            val tap = t("Tap to preview the light effect", "轻触预览光效")
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color(0xff080f22))
                .clickable(role = Role.Button, onClickLabel = tap) { forward = !forward }
                .padding(top = 6.dp,bottom=20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                FluoriteStage(Modifier.fillMaxWidth().aspectRatio(2.1f), phase)
                Text(tap, color = Color(0xff8de8ff), fontSize = 15.sp,lineHeight=22.sp)
            }
            Spacer(Modifier.height(28.dp))
            Text(t("Conversation preview", "对话预览"), Modifier.fillMaxWidth(), color=Color(0xff4c627b),fontSize=14.sp)
            Spacer(Modifier.height(16.dp))
            Text(t("Where does the light go?", "灯光去了哪里？"), Modifier.align(Alignment.End)
                .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xffddeeff),Color(0xffe2e9fd))),
                    FluoriteCut).padding(horizontal=16.dp,vertical=10.dp),
                color=androidx.compose.material3.MaterialTheme.colorScheme.onSurface,fontSize=16.sp, lineHeight=24.sp)
            Spacer(Modifier.height(16.dp))
            Text(t("It softens into the blue of your message.", "它化进了消息里那一抹浅蓝。"),
                Modifier.fillMaxWidth(),color=androidx.compose.material3.MaterialTheme.colorScheme.onSurface,fontSize=16.sp,lineHeight=24.sp)
        }
    }
}

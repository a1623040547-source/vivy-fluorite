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
        fun t(en: String, cn: String) = if (zh) cn else en
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(R.drawable.fluorite),
                t("A glint of stage light in Vivy’s eye","映在 Vivy 眼中的舞台光"),
                Modifier.fillMaxWidth().aspectRatio(2f).clip(RoundedCornerShape(24.dp)),
                contentScale=androidx.compose.ui.layout.ContentScale.Crop)
            Spacer(Modifier.height(24.dp))
            Text("Sing My Pleasure", Modifier.fillMaxWidth(), color=Color(style.ink), fontSize=30.sp,
                lineHeight=38.sp, letterSpacing=(-.7).sp, fontWeight=FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(t("The stage lights meet in a V. When you start writing, the light recedes to the edge of your words.",
                "两束舞台光交汇成 V。开始书写，光就退到字句的边缘。"),
                Modifier.fillMaxWidth(), color=Color(0xff4c627b), fontSize=16.sp, lineHeight=25.sp)
            Spacer(Modifier.height(22.dp))
            var forward by remember { mutableStateOf(false) }
            val phase by animateFloatAsState(if (forward) 1f else 0f, tween(760), label = "Fluorite")
            val tap = t("Touch the light to send a pulse", "轻触，让光沿声波散开")
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Color.White)
                .clickable(role = Role.Button, onClickLabel = tap) { forward = !forward }
                .padding(top = 6.dp,bottom=20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                FluoriteStage(Modifier.fillMaxWidth().aspectRatio(2.1f), phase)
                Text(tap, color = Color(style.accent), fontSize = 15.sp,lineHeight=22.sp)
            }
        }
    }
}

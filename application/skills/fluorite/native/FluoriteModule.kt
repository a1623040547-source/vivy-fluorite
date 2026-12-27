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
    override val drawsSurface = true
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
        var sent by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
        val phase by animateFloatAsState(if (sent) 1f else 0f, tween(420), label = "Stage light")
        val frost=Color(0xff8de8ff)
        val label=if (sent) t("Replay the scene", "重看演示") else t("Preview a conversation", "预览对话")
        Box(Modifier.fillMaxWidth().heightIn(min=372.dp).clip(FluoriteCut).background(Color(0xff080f22))) {
            FluoriteStage(Modifier.matchParentSize(),phase)
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("Sing my pleasure", color=Color.White, fontSize=27.sp, lineHeight=33.sp,
                    fontWeight=FontWeight.SemiBold, letterSpacing=(-.6).sp)
                Spacer(Modifier.height(12.dp))
                Text(t("Stage lights fade into the edges as you talk.", "对话开始，光退到舞台两侧。"),
                    color=Color(0xffbbd5ef),fontSize=15.sp,lineHeight=22.sp)
                Spacer(Modifier.height(32.dp))
                androidx.compose.animation.Crossfade(sent, Modifier.fillMaxWidth().heightIn(min=144.dp),
                    animationSpec=tween(240),label="Scene") { active ->
                    if (!active) {
                        Box(Modifier.fillMaxWidth().height(144.dp),contentAlignment=Alignment.Center) {
                            androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(R.drawable.vi_launch),
                                null,Modifier.size(144.dp))
                        }
                    } else Column(Modifier.fillMaxWidth()) {
                        Text(t("Where did the light go?", "光去了哪里？"), Modifier.align(Alignment.End)
                            .background(FluoritePorcelain,FluoriteCut).padding(horizontal=16.dp,vertical=10.dp),
                            color=Color(0xff0e223b),fontSize=16.sp,lineHeight=24.sp)
                        Spacer(Modifier.height(20.dp))
                        Text(t("Here, along the edge of your message.", "在你发出的消息边缘。"),
                            color=Color.White,fontSize=16.sp,lineHeight=24.sp)
                    }
                }
                Spacer(Modifier.height(30.dp))
                Row(Modifier.align(Alignment.End).clip(FluoriteCut).background(frost)
                    .clickable(role=Role.Button){ sent=!sent }.heightIn(min=48.dp).padding(horizontal=16.dp),
                    verticalAlignment=Alignment.CenterVertically){
                    Text(label,color=Color(0xff0e223b),fontWeight=FontWeight.SemiBold,fontSize=15.sp)
                }
            }
        }
    }
}

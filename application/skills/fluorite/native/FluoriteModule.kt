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
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import android.content.ClipData
import kotlinx.coroutines.launch
import java.util.Locale
import org.json.JSONObject

internal class FluoriteModule : SkillModule, SkillPages {
    override val id = "fluorite"
    override val actions = setOf("palette", "edition")
    override val drawsSurface = true
    override val routes = setOf("stage")

    private fun contrast(foreground: Int, background: Int): Double {
        val a = android.graphics.Color.luminance(foreground) + .05
        val b = android.graphics.Color.luminance(background) + .05
        return maxOf(a,b) / minOf(a,b)
    }

    private fun installedVersion(host: Main) =
        host.skills.library.installed().firstOrNull { it.id == id }?.version

    private fun edition(guide: SkillGuide) {
        val host = guide.host
        val version = installedVersion(host) ?: return guide.fail("unavailable")
        val data = JSONObject().put("installedVersion", version)
            .put("installedBuild", host.skills.installedBuild)
            .put("delivery", "source_update").put("runtimeSwitch", false)
            .put("fullAccess", host.skills.fullAccess)
        host.workspace.execute {
            val target = host.skills.target()
            val state = runCatching {
                check(!target.optBoolean("unavailable"))
                val path = WorkspacePath.resolve(target.getString("path"))
                data.put("hostWorkspace", path.host())
                val root = "application/skills/$id/"
                if (!path.host() || !root.startsWith(path.root)) return@runCatching "outside_scope"
                val prefix = root.removePrefix(path.root)
                val draft = host.skills.workspace.workingSource()
                data.put("moduleVisible", draft.has(prefix + "native/FluoriteModule.kt"))
                val manifest = (draft.opt(prefix + "skill.json") as? String)
                    ?: return@runCatching "manifest_missing"
                val sourceVersion = runCatching {
                    val entry = JSONObject(manifest)
                    require(entry.getString("id") == id)
                    entry.getString("version").takeIf { it.isNotBlank() }
                }.getOrNull() ?: return@runCatching "invalid_manifest"
                data.put("sourceVersion", sourceVersion)
                "visible"
            }.getOrDefault("unavailable")
            val now = host.skills.target()
            val same = listOf("id","path","revision").all { target.optString(it) == now.optString(it) }
            host.runOnUiThread {
                if (!guide.current()) return@runOnUiThread
                if (!same) guide.fail("workspace_changed")
                else guide.finish(JSONObject().put("ok", true).put("data", data.put("sourceState", state)))
            }
        }
    }

    override fun execute(guide: SkillGuide, request: JSONObject) {
        if (request.optString("action") == "edition") return edition(guide)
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

    @OptIn(ExperimentalLayoutApi::class)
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
                installedVersion(host)?.let { version ->
                    Text(t("Installed · Fluorite $version", "已安装 · 萤石 $version"),
                        color=frost, fontSize=14.sp, lineHeight=20.sp)
                    Spacer(Modifier.height(8.dp))
                }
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
        val clipboard = LocalClipboard.current
        val scope = rememberCoroutineScope()
        var notice by remember { mutableStateOf("") }
        Column(Modifier.fillMaxWidth().padding(horizontal=4.dp)) {
            Text(t("Theme changes take effect after a Vivy update.", "主题随 Vivy 更新生效。"),
                color=Color.White, fontSize=17.sp, fontWeight=FontWeight.SemiBold)
            Text(t("Copy a request, then paste it in a Vivy project chat.",
                "复制需求，在 Vivy 工程会话中粘贴并发送。"),
                color=Color(0xffbbd5ef), fontSize=14.sp, lineHeight=21.sp)
            val intents = listOf(
                t("Apply changes", "应用改动") to t(
                    "Check the pending Fluorite changes in Vivy, verify them and prepare an update if needed.",
                    "检查 Vivy 中未生效的萤石主题改动，验证后按需更新。"),
                t("Customize", "继续改造") to t(
                    "I want to customize the Fluorite theme in Vivy. Here’s what I want to change: ",
                    "我想继续改造 Vivy 的萤石主题，具体希望调整："),
                t("Restore default", "恢复默认") to t(
                    "Check how to remove Fluorite from Vivy and restore the default appearance. Preserve my other changes and verify before updating.",
                    "核对萤石主题的改动，恢复 Vivy 默认外观，保留其他修改，验证后再更新。")
            )
            androidx.compose.foundation.layout.FlowRow(Modifier.fillMaxWidth(),
                horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                intents.forEach { (title, prompt) ->
                    Row(Modifier.clickable(role=Role.Button,
                        onClickLabel=t("Copy request", "复制需求")) {
                        scope.launch {
                            try {
                                clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(title,prompt)))
                                notice=t("Copied · $title", "已复制 · $title")
                            } catch (cancel: kotlinx.coroutines.CancellationException) {
                                throw cancel
                            } catch (_: Exception) {
                                notice=t("Couldn’t copy the request", "复制失败")
                            }
                        }
                    }.heightIn(min=48.dp), verticalAlignment=Alignment.CenterVertically) {
                        Text(title, color=frost, fontSize=15.sp, fontWeight=FontWeight.Medium)
                    }
                }
            }
            if (notice.isNotEmpty()) Text(notice, color=Color(0xffbbd5ef), fontSize=14.sp)
        }
    }
}

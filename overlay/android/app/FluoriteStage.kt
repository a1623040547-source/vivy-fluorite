package app.vivy.android

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp

internal val FluoritePorcelain = Brush.horizontalGradient(listOf(Color(0xfff8fcff),Color(0xffd3edf9),Color(0xffb1d8ee),Color(0xffe6faff)))
internal val FluoriteCut = CutCornerShape(0.dp,14.dp,0.dp,14.dp)

@Composable
internal fun FluoriteStage(modifier: Modifier, phase: Float = 0f) {
    Box(modifier.drawWithCache {
        val w=size.width
        val h=size.height
        val ice=Color(0xff67e0ff)
        val wash=Brush.radialGradient(listOf(Color(0xff153653), Color.Transparent),Offset(.8f*w,0f),w*.82f)
        val sky=List(63) { i -> Offset(w*((i*71)%131)/131f,h*((i*43)%97)/97f) }
        val lift=minOf(w*.36f,h*.22f)
        val beams=List(12){ i ->
            val y=i*lift*.038f + phase*lift*.38f
            Path().apply {
                moveTo(-w*.1f,lift*.78f+y*.15f)
                cubicTo(w*.21f,lift*.28f+y,w*.7f,lift*1.76f,w*1.1f,-lift*.08f+y*1.6f)
            }
        }
        val ribbon=Brush.horizontalGradient(listOf(Color.Transparent,ice.copy(.095f),ice.copy(.54f)))
        onDrawBehind {
            drawRect(wash)
            sky.forEachIndexed { i,p -> drawCircle(Color.White.copy(if(i%5==0).32f else .14f),(.48f+i%3*.17f).dp.toPx(),p) }
            fun light(alpha:Float) {
                beams.forEachIndexed { i,path ->
                    drawPath(path,ribbon,alpha*when(i){2,9->1f;else->.32f},
                        style=androidx.compose.ui.graphics.drawscope.Stroke(when(i){4->12.dp;9->1.6.dp;else->.55.dp}.toPx()))
                }
            }
            light(1f)
            drawContext.canvas.save()
            drawContext.canvas.translate(0f,h-lift*1.76f)
            light(.82f)
            drawContext.canvas.restore()
        }
    })
}

internal fun Modifier.fluoriteBlend() = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithCache {
    val falloff=Brush.verticalGradient(0f to Color.Transparent, .22f to Color.White, .70f to Color.White,1f to Color.Transparent)
    onDrawWithContent { drawContent(); drawRect(falloff,blendMode=BlendMode.DstIn) }
}

// The host initializes its light chrome after inflating the launch layout.
// Set the icon appearance before this surface draws, without delaying the first frame.
class FluoriteOpening(context: android.content.Context, attrs: android.util.AttributeSet) :
    android.widget.FrameLayout(context, attrs) {
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val window = (context as? android.app.Activity)?.window ?: return
        androidx.core.view.OneShotPreDrawListener.add(this) {
            val bars = androidx.core.view.WindowCompat.getInsetsController(window, this)
            bars.isAppearanceLightStatusBars = false
            bars.isAppearanceLightNavigationBars = false
        }
    }
}

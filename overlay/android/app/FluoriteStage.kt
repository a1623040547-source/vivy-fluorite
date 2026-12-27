package app.vivy.android

import androidx.compose.runtime.Composable
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import kotlin.math.*

/** A single still sound field, redrawn only during a finite response to touch. */
@Composable
internal fun FluoriteStage(modifier: Modifier, phase: Float = 0f) {
    Canvas(modifier) {
        val u = min(size.width/320f,size.height/150f)
        val cyan = Color(0xff007482)
        val blue = Color(0xff1558a7)
        val indigo = Color(0xff6862bf)
        val glow = Color(0xff55e4e6)
        val night = Color(0xff11233f)
        val pulse = sin(phase * PI).toFloat()
        translate(center.x,center.y) {
            scale(u,u,Offset.Zero) {
                drawCircle(Brush.radialGradient(listOf(Color(0x5e84edf2),Color(0x0071d2ec)), Offset.Zero,76f),76f,Offset.Zero)
                // The voice opens out into fine, paired ribbons.
                for (side in listOf(-1f,1f)) {
                    for (line in 0..8) {
                        val edge = Path()
                        val k = line/8f
                        for (j in 0..125) {
                            val t = j/125f
                            val x = 31f + t*125f
                            val y = (sin(t*PI*2 + k*1.7 + phase*PI*2) * (18+14*pulse) *
                                sin(t*PI) + (k-.5f)*(1-t)*28).toFloat()
                            if (j==0) edge.moveTo(x*side,y*side) else edge.lineTo(x*side,y*side)
                        }
                        drawPath(edge, Brush.linearGradient(listOf(if(side>0) blue else cyan,indigo.copy(.02f)),
                            Offset(side*30f,0f),Offset(side*156f,0f)),style=Stroke(if(line==0)1.6f else .76f))
                    }
                }
                drawCircle(blue.copy(.14f),57f,Offset.Zero,style=Stroke(.65f))
                for (i in 0..59) rotate(i*6f,Offset.Zero) {
                    drawLine(blue.copy(if(i%5==0).67f else .24f),Offset(0f,-52f),
                        Offset(0f,if(i%5==0)-47f else -50f),if(i%5==0)1.25f else .75f)
                }
                rotate(phase*120f,Offset.Zero) {
                    for (i in 0..2) drawArc(listOf(blue,cyan,indigo)[i],120f*i-66f,94f,false,
                        Offset(-41f,-41f),Size(82f,82f),style=Stroke(2.4f,cap=StrokeCap.Round))
                    drawCircle(glow,3f,Offset(0f,-57f))
                }
                drawCircle(Brush.linearGradient(listOf(night,blue,cyan),Offset(-19f,-22f),Offset(15f,27f)),34f+pulse*2,Offset.Zero)
                fun facet(c: Color, vararg xy: Int) {
                    val p=Path()
                    p.moveTo(xy[0].toFloat(),xy[1].toFloat())
                    for(i in 2 until xy.size step 2) p.lineTo(xy[i].toFloat(),xy[i+1].toFloat())
                    p.close()
                    drawPath(p,c)
                }
                facet(Color.White,-23,-14,-10,-10,0,9,-5,20)
                facet(glow,-23,-14,-10,-10,-12,-5)
                facet(Color.White,-5,20,10,-10,23,-14,5,20)
                facet(Color(0xffa9cffa),-5,20,23,-14,5,20)
                facet(glow,0,-16,5,-9,0,-2,-5,-9)
                facet(Color.White,0,-16,0,-2,-5,-9)
            }
        }
    }
}

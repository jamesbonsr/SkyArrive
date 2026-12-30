package com.skydive
import android.content.Context
import android.graphics.*
import android.view.View

class Header(c: Context) : View(c) {
  private val d = resources.displayMetrics.density
  private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; strokeCap = Paint.Cap.ROUND }
  private val blue = Color.rgb(0, 150, 255)
  override fun onMeasure(w: Int, h: Int) = setMeasuredDimension(MeasureSpec.getSize(w), (270 * d).toInt())
  override fun onDraw(c: Canvas) {
    val x = width / 2f; val y = 62 * d
    val t = (System.currentTimeMillis() % 360000) / 1000f
    p.style = Paint.Style.STROKE; p.color = blue; p.strokeWidth = 3 * d
    p.setShadowLayer(12 * d, 0f, 0f, blue)
    for (i in 0..2) c.drawArc(x - 48 * d, y - 48 * d, x + 48 * d, y + 48 * d, t * 60 + i * 120, 70f, false, p)
    c.drawPath(Path().apply {
      moveTo(x, y - 30 * d); lineTo(x + 26 * d, y + 18 * d); lineTo(x, y + 6 * d); lineTo(x - 26 * d, y + 18 * d); close()
    }, p)
    p.style = Paint.Style.FILL; p.color = Color.WHITE; p.textSize = 30 * d; p.letterSpacing = .35f
    c.drawText("SKYDIVE", x, 150 * d, p)
    p.color = blue; p.textSize = 13 * d; p.letterSpacing = .15f
    c.drawText(SkyService.state, x, 178 * d, p)
    val my = 225 * d
    val tone = if (SkyService.mic) blue else Color.GRAY
    p.color = tone; p.setShadowLayer(8 * d, 0f, 0f, tone)
    c.drawRoundRect(x - 6 * d, my - 16 * d, x + 6 * d, my + 6 * d, 6 * d, 6 * d, p)
    p.style = Paint.Style.STROKE; p.strokeWidth = 2 * d
    c.drawArc(x - 11 * d, my - 10 * d, x + 11 * d, my + 12 * d, 0f, 180f, false, p)
    c.drawLine(x, my + 12 * d, x, my + 18 * d, p)
    if (SkyService.mic) {
      val pulse = (t % 1.2f) / 1.2f
      p.alpha = ((1 - pulse) * 200).toInt()
      c.drawCircle(x, my, (22 + pulse * 14 + SkyService.level.coerceIn(0f, 10f)) * d, p)
      p.alpha = 255
    }
    p.clearShadowLayer()
    postInvalidateDelayed(33)
  }
}

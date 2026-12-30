package com.skydive
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.*

class MainActivity : Activity() {
  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    val s = Store(this); val blue = Color.rgb(0, 140, 255)
    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 40, 40, 40) }
    fun text(t: String, size: Float) = TextView(this).apply { text = t; textSize = size; setTextColor(blue); box.addView(this) }
    fun field(h: String, v: String) = EditText(this).apply { hint = h; setText(v); box.addView(this) }
    fun button(t: String, f: () -> Unit) = Button(this).apply { text = t; setOnClickListener { f() }; box.addView(this) }
    box.addView(Header(this))
    val log = text("", 14f)
    val order = field("Orden", "")
    val key = field(if (s.apiKey.isEmpty()) "API Key" else "API Key guardada", "")
    key.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
    val model = field("ID del modelo", s.p.getString("model", "gpt-6-luna")!!)
    val pin = field("Precio entrada $/millón", s.p.getString("in", "0.10")!!)
    val pout = field("Precio salida $/millón", s.p.getString("out", "0.50")!!)
    val budget = field("Presupuesto $", s.p.getString("budget", "5")!!)
    fun save() {
      if (key.text.isNotBlank()) { s.apiKey = key.text.toString().trim(); key.setText("") }
      s.p.edit().putString("model", model.text.toString().trim()).putString("in", pin.text.toString())
        .putString("out", pout.text.toString()).putString("budget", budget.text.toString()).apply()
    }
    button("Ejecutar") {
      save()
      SkyService.instance?.run(order.text.toString()) ?: Toast.makeText(this, "Activa la accesibilidad", Toast.LENGTH_LONG).show()
    }
    button("Activar voz") {
      save()
      if (checkSelfPermission("android.permission.RECORD_AUDIO") != 0) requestPermissions(arrayOf("android.permission.RECORD_AUDIO"), 1)
      else SkyService.instance?.let { startForegroundService(Intent(this, MicService::class.java)); it.startVoice() }
        ?: Toast.makeText(this, "Activa la accesibilidad", Toast.LENGTH_LONG).show()
    }
    button("Probar conexión") {
      save()
      Thread {
        val r = try {
          val c = java.net.URL("https://api.openai.com/v1/models/" + s.p.getString("model", "")).openConnection() as java.net.HttpURLConnection
          c.setRequestProperty("Authorization", "Bearer ${s.apiKey}")
          if (c.responseCode == 200) "Conexión correcta" else "Error ${c.responseCode}"
        } catch (e: Exception) { "Sin conexión" }
        runOnUiThread { Toast.makeText(this, r, Toast.LENGTH_LONG).show() }
      }.start()
    }
    button("Detener") { SkyService.running = false; SkyService.instance?.stopVoice(); stopService(Intent(this, MicService::class.java)) }
    button("Activar accesibilidad") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
    fun show() { log.text = "Gasto estimado: $%.4f\n%s".format(s.p.getFloat("spent", 0f), SkyService.log) + "\nHistorial:\n" + s.p.getString("hist", "") }
    SkyService.onLog = { show() }; show()
    fun panel() = android.graphics.drawable.GradientDrawable().apply {
      setColor(Color.argb(170, 20, 26, 40)); cornerRadius = 36f; setStroke(2, Color.argb(130, 0, 150, 255)) }
    for (i in 1 until box.childCount) {
      val v = box.getChildAt(i) as TextView
      v.background = panel(); v.setPadding(36, 30, 36, 30)
      v.setTextColor(if (v is Button) blue else Color.WHITE); v.setHintTextColor(Color.GRAY)
      (v.layoutParams as LinearLayout.LayoutParams).setMargins(0, 12, 0, 12)
    }
    setContentView(ScrollView(this).apply { setBackgroundColor(Color.rgb(8, 8, 12)); fitsSystemWindows = true; addView(box) })
  }
}

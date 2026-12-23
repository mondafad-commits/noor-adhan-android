package ly.nooradhan.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.*

class MainActivity : Activity() {
    private var count = 0
    private val lat = Math.toRadians(32.3754)
    private val lon = Math.toRadians(15.0925)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(24, 28, 24, 24) }
        root.setBackgroundColor(0xFFF5F7F2.toInt())
        fun label(text: String, size: Float, color: Int = 0xFF183B32.toInt(), bold: Boolean = false): TextView = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color); gravity = Gravity.CENTER
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(8, 10, 8, 10)
        }
        root.addView(label("نُور | المؤذن", 30f, 0xFF176B55.toInt(), true))
        root.addView(label("مواقيت الصلاة • مصراتة", 17f))
        val today = SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar")).format(Calendar.getInstance().time)
        root.addView(label(today, 15f, 0xFF66736D.toInt()))
        val times = prayerTimes()
        val names = listOf("الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء")
        names.forEachIndexed { i, name ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(18, 5, 18, 5); setBackgroundColor(if (i % 2 == 0) 0xFFFFFFFF.toInt() else 0xFFEAF0EA.toInt()) }
            val n = TextView(this).apply { text = name; textSize = 19f; setTextColor(0xFF183B32.toInt()); setPadding(8, 12, 8, 12) }
            val t = TextView(this).apply { text = times[i]; textSize = 19f; typeface = Typeface.DEFAULT_BOLD; setTextColor(0xFF176B55.toInt()); gravity = Gravity.END; setPadding(8, 12, 8, 12) }
            row.addView(n, LinearLayout.LayoutParams(0, -2, 1f)); row.addView(t, LinearLayout.LayoutParams(0, -2, 1f))
            root.addView(row, LinearLayout.LayoutParams(-1, -2))
        }
        root.addView(label("اتجاه القبلة من مصراتة: ${qibla()}°", 17f, 0xFF176B55.toInt(), true))
        root.addView(label("المسبحة الإلكترونية", 21f, 0xFF183B32.toInt(), true))
        val counter = label(" $count ", 34f, 0xFF176B55.toInt(), true)
        root.addView(counter)
        val tap = Button(this).apply { text = "تسبيح"; textSize = 20f; setOnClickListener { count++; counter.text = count.toString() } }
        root.addView(tap, LinearLayout.LayoutParams(-1, -2))
        val reset = Button(this).apply { text = "تصفير العداد"; setOnClickListener { count = 0; counter.text = "0" } }
        root.addView(reset)
        root.addView(label("الحساب التقريبي: رابطة العالم الإسلامي • مصراتة", 12f, 0xFF77827C.toInt()))
        val scroll = ScrollView(this); scroll.addView(root); setContentView(scroll)
    }

    private fun qibla(): Int {
        val kaabaLat = Math.toRadians(21.4225); val kaabaLon = Math.toRadians(39.8262)
        val dLon = kaabaLon - lon
        val y = sin(dLon); val x = cos(lat) * tan(kaabaLat) - sin(lat) * cos(dLon)
        return ((Math.toDegrees(atan2(y, x)) + 360) % 360).roundToInt()
    }

    private fun prayerTimes(): List<String> {
        val cal = Calendar.getInstance(); val day = cal.get(Calendar.DAY_OF_YEAR)
        val gamma = 2.0 * PI / 365.0 * (day - 1)
        val eq = 229.18 * (0.000075 + 0.001868*cos(gamma) - 0.032077*sin(gamma) - 0.014615*cos(2*gamma) - 0.040849*sin(2*gamma))
        val decl = 0.006918 - 0.399912*cos(gamma) + 0.070257*sin(gamma) - 0.006758*cos(2*gamma) + 0.000907*sin(2*gamma) - 0.002697*cos(3*gamma) + 0.00148*sin(3*gamma)
        val noon = 12.0 + 2.0 - lon * 180.0 / PI / 15.0 - eq / 60.0
        fun angle(a: Double): Double { val v = (sin(Math.toRadians(a)) - sin(lat)*sin(decl)) / (cos(lat)*cos(decl)); return Math.toDegrees(acos(v.coerceIn(-1.0,1.0))) / 15.0 }
        fun fmt(v: Double): String { val mins = ((v * 60).roundToInt() + 1440) % 1440; return String.format(Locale("ar"), "%02d:%02d", mins/60, mins%60) }
        val fajr = noon - angle(-18.0); val sunrise = noon - angle(-0.833); val sunset = noon + angle(-0.833)
        val asrAngle = atan(1.0 / (1.0 + tan(abs(lat - decl))))
        val asr = noon + Math.toDegrees(acos(((sin(asrAngle)-sin(lat)*sin(decl))/(cos(lat)*cos(decl))).coerceIn(-1.0,1.0))) / 15.0
        val isha = noon + angle(-17.0)
        return listOf(fmt(fajr), fmt(sunrise), fmt(noon), fmt(asr), fmt(sunset), fmt(isha))
    }
}

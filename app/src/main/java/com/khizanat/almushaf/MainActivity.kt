package com.khizanat.almushaf

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.animation.DecelerateInterpolator
import android.widget.*

class MainActivity : Activity() {
    private val green = Color.rgb(7, 59, 50)
    private val gold = Color.rgb(200, 164, 93)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(green)
        }
        val title = TextView(this).apply {
            text = "خَزَانَةُ الْمُصْحَف"
            textSize = 30f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "رفيقك لقراءة القرآن الكريم"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 28)
        }
        page.addView(title)
        page.addView(subtitle)
        fun addSection(label: String, detail: String) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18, 18, 18, 18)
                setBackgroundColor(Color.rgb(13, 78, 66))
            }
            val heading = TextView(this).apply {
                text = label
                textSize = 20f
                setTextColor(gold)
            }
            val body = TextView(this).apply {
                text = detail
                textSize = 14f
                setTextColor(Color.WHITE)
                setPadding(0, 8, 0, 0)
            }
            card.addView(heading); card.addView(body)
            val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 14 }
            page.addView(card, params)
        }
        addSection("القرآن الكريم", "تصفح السور والأجزاء والأحزاب والأرباع")
        addSection("التفسير", "مساحة مخصصة لعرض تفسير الآيات")
        addSection("التلاوات", "مساحة مخصصة للاستماع إلى التلاوات")
        val note = TextView(this).apply {
            text = "نسخة تجريبية للواجهة — لم يُضف نص المصحف أو ملفات التلاوة بعد."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 0)
        }
        page.addView(note)
        setContentView(ScrollView(this).apply { addView(page) })
    }
}

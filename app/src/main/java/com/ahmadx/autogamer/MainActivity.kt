package com.ahmadx.autogamer

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val prefs by lazy { getSharedPreferences("gamer", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 52, 36, 32)
        }
        root.addView(TextView(this).apply {
            text = "AHMAD X AUTO GAMER"
            textSize = 25f
        })
        root.addView(TextView(this).apply {
            text = "\nمساعد Bubble Shooter\nفعّل خدمة إمكانية الوصول أولًا، ثم افتح اللعبة وشغّل المساعدة من هنا."
            textSize = 16f
        })
        root.addView(Button(this).apply {
            text = "إعداد خدمة إمكانية الوصول"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        status = TextView(this).apply { textSize = 17f; setPadding(0, 24, 0, 12) }
        root.addView(status)
        root.addView(Button(this).apply {
            text = "تشغيل / إيقاف اللعب التلقائي"
            setOnClickListener {
                val next = !prefs.getBoolean("enabled", false)
                prefs.edit().putBoolean("enabled", next).apply()
                updateStatus()
                Toast.makeText(this@MainActivity, if (next) "تم تشغيل المساعدة" else "تم إيقاف المساعدة", Toast.LENGTH_SHORT).show()
            }
        })
        root.addView(TextView(this).apply {
            text = "\nملاحظة: يعمل التصويب التجريبي داخل ساحة Bubble Shooter فقط. لا ينقر على الإعلانات أو روابطها. إذا لم يتعرف على الكرة الحالية يتوقف بدلًا من التخمين."
            textSize = 14f
        })
        setContentView(root)
        updateStatus()
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        if (::status.isInitialized) status.text =
            if (prefs.getBoolean("enabled", false)) "الحالة: التشغيل مفعّل" else "الحالة: متوقف"
    }
}

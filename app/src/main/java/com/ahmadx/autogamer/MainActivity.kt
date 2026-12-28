package com.ahmadx.autogamer

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val captureRequest = 4102
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        layout.addView(TextView(this).apply {
            text = "AHMAD X AUTO GAMER\n\nالنسخة التأسيسية"
            textSize = 24f
        })
        layout.addView(TextView(this).apply {
            text = "\nهذه النسخة تجهّز أذونات أندرويد فقط. تحليل الفقاعات والتصويب واللعب الآلي قيد التطوير ولم يُفعّل بعد. لن ينقر التطبيق على الإعلانات أو أزرار التثبيت."
            textSize = 16f
        })
        layout.addView(Button(this).apply {
            text = "فتح إعدادات إمكانية الوصول"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        layout.addView(Button(this).apply {
            text = "طلب إذن التقاط الشاشة"
            setOnClickListener {
                val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                startActivityForResult(manager.createScreenCaptureIntent(), captureRequest)
            }
        })
        setContentView(layout)
    }
    @Deprecated("Deprecated by Android; retained for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == captureRequest) {
            val msg = if (resultCode == RESULT_OK && data != null)
                "تمت الموافقة على التقاط الشاشة لهذه الجلسة."
            else "لم يتم منح إذن التقاط الشاشة."
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
        }
    }
}

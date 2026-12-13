package ru.ipek.schedulewidget

import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(48, 48, 48, 48) }
        val title = TextView(this).apply { text = "Виджет расписания ИПЭК (В-24-1)"; textSize = 20f; gravity = Gravity.CENTER }
        val desc = TextView(this).apply { text = "\nУдерживайте палец на пустом месте главного экрана → Виджеты → найдите «Расписание ИПЭК» и перетащите на рабочий стол."; textSize = 15f; gravity = Gravity.CENTER }
        val btn = Button(this).apply { text = "Обновить данные виджета"; setOnClickListener { ScheduleWidgetProvider.updateAllWidgets(this@MainActivity); Toast.makeText(this@MainActivity, "Обновление запущено!", Toast.LENGTH_SHORT).show() } }
        layout.addView(title); layout.addView(desc); layout.addView(btn)
        setContentView(layout)
    }
}

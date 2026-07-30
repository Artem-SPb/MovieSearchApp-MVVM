package com.artspb.moviesearchapp.ui.poster

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.artspb.moviesearchapp.R
import com.artspb.moviesearchapp.ui.inspector.ArchitectureFlowMonitor
import com.artspb.moviesearchapp.ui.inspector.LayerType
import com.bumptech.glide.Glide

// Экран с подробной информацией о выбранном фильме на слое UI.
// По аналогии с уроком курса, этот экран принимает чистые данные из модели Domain через Intent,
// не вникая в сетевые подробности.
class PosterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_poster)

        val btnBack: Button = findViewById(R.id.btnBack)
        val posterImage: ImageView = findViewById(R.id.posterImage)
        val tvTitle: TextView = findViewById(R.id.tvTitle)
        val tvTypeBadge: TextView = findViewById(R.id.tvTypeBadge)
        val tvYear: TextView = findViewById(R.id.tvYear)

        val title = intent.getStringExtra("EXTRA_TITLE") ?: ""
        val image = intent.getStringExtra("EXTRA_IMAGE") ?: ""
        val type = intent.getStringExtra("EXTRA_TYPE") ?: ""
        val year = intent.getStringExtra("EXTRA_YEAR") ?: ""

        tvTitle.text = title
        tvTypeBadge.text = type.uppercase()
        tvYear.text = year

        // Загружаю постер крупным планом с помощью библиотеки Glide
        Glide.with(this)
            .load(image)
            .centerCrop()
            .into(posterImage)

        ArchitectureFlowMonitor.logStep(
            layer = LayerType.UI,
            title = "Отображение PosterActivity",
            details = "Переход на экран постера. Данные отображены из бизнес-модели Domain",
            payloadPreview = "Movie(title='$title', type='$type', year='$year')"
        )

        btnBack.setOnClickListener {
            finish()
        }
    }
}

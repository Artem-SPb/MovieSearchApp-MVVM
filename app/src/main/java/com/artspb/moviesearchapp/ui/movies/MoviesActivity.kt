package com.artspb.moviesearchapp.ui.movies

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.artspb.moviesearchapp.Creator
import com.artspb.moviesearchapp.R
import com.artspb.moviesearchapp.domain.api.MoviesInteractor
import com.artspb.moviesearchapp.domain.models.Movie
import com.artspb.moviesearchapp.ui.inspector.ArchitectureBottomSheetDialog
import com.artspb.moviesearchapp.ui.inspector.ArchitectureFlowMonitor
import com.artspb.moviesearchapp.ui.inspector.FlowStep
import com.artspb.moviesearchapp.ui.inspector.LayerType
import com.artspb.moviesearchapp.ui.poster.PosterActivity

// Моя главная Activity, отвечающая за отображение UI.
// После рефакторинга по Clean Architecture она освобождена от всей сетевой логики Retrofit и Gson.
// Теперь она общается с бизнес-логикой исключительно через чистый интерфейс MoviesInteractor,
// полученный от нашего локатора зависимостей Creator.
class MoviesActivity : AppCompatActivity(), ArchitectureFlowMonitor.FlowStepListener {

    private lateinit var searchButton: Button
    private lateinit var queryInput: EditText
    private lateinit var placeholderMessage: TextView
    private lateinit var moviesList: RecyclerView

    // Элементы интерактивной HUD-панели (Вау-эффект для портфолио)
    private lateinit var hudFlowCard: View
    private lateinit var btnOpenFlowLog: Button
    private lateinit var tvHudStatus: TextView
    private lateinit var pillUi: TextView
    private lateinit var pillDomain: TextView
    private lateinit var pillData: TextView
    private lateinit var pillMapping: TextView

    private val movies = ArrayList<Movie>()
    private val adapter = MoviesAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        title = "Поиск фильмов (Clean Architecture)"

        // Привязываю переменные к элементам из XML-разметки
        placeholderMessage = findViewById(R.id.placeholderMessage)
        searchButton = findViewById(R.id.searchButton)
        queryInput = findViewById(R.id.queryInput)
        moviesList = findViewById(R.id.moviesRecyclerView)

        hudFlowCard = findViewById(R.id.hudFlowCard)
        btnOpenFlowLog = findViewById(R.id.btnOpenFlowLog)
        tvHudStatus = findViewById(R.id.tvHudStatus)
        pillUi = findViewById(R.id.pillUi)
        pillDomain = findViewById(R.id.pillDomain)
        pillData = findViewById(R.id.pillData)
        pillMapping = findViewById(R.id.pillMapping)

        // Настраиваю список фильмов
        adapter.movies = movies
        moviesList.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        moviesList.adapter = adapter

        // При нажатии на фильм перехожу на экран с постером (PosterActivity), передавая данные из чистой модели Movie
        adapter.onMovieClick = { movie ->
            ArchitectureFlowMonitor.logStep(
                layer = LayerType.UI,
                title = "Клик по карточке фильма",
                details = "Передача чистой модели Domain в PosterActivity через Intent",
                payloadPreview = "Movie(title='${movie.title}', id='${movie.id}')"
            )

            val intent = Intent(this, PosterActivity::class.java).apply {
                putExtra("EXTRA_TITLE", movie.title)
                putExtra("EXTRA_IMAGE", movie.image)
                putExtra("EXTRA_TYPE", movie.resultType)
                putExtra("EXTRA_YEAR", movie.description)
            }
            startActivity(intent)
        }

        // Сразу при запуске показываю подсказку (Empty State)
        showMessage("Введите название фильма на английском\n(например: Inception, Matrix, Batman)", "")

        val openLogAction = View.OnClickListener {
            ArchitectureBottomSheetDialog().show(supportFragmentManager, ArchitectureBottomSheetDialog.TAG)
        }
        btnOpenFlowLog.setOnClickListener(openLogAction)
        hudFlowCard.setOnClickListener(openLogAction)

        // Логика нажатия кнопки поиска
        searchButton.setOnClickListener {
            val query = queryInput.text.toString().trim()

            if (query.isNotEmpty()) {
                ArchitectureFlowMonitor.clearHistory()
                resetHudPills()

                ArchitectureFlowMonitor.logStep(
                    layer = LayerType.UI,
                    title = "MoviesActivity.searchButton.onClick()",
                    details = "Инициация поиска в UI слое. Вызов Creator.provideMoviesInteractor().searchMovies()",
                    payloadPreview = "query = '$query'"
                )

                // Получаю Interactor через Creator и выполняю поиск.
                // ВАЖНО: Никаких сетевых деталей здесь нет, UI-слой просто ждет список чистых моделей в коллбеке.
                Creator.provideMoviesInteractor().searchMovies(query, object : MoviesInteractor.MoviesConsumer {
                    override fun consume(foundMovies: List<Movie>) {
                        // Так как сетевой запрос выполнялся в фоновом потоке Interactor-а,
                        // обязательно переключаюсь на главный поток (runOnUiThread) для обновления UI!
                        runOnUiThread {
                            ArchitectureFlowMonitor.logStep(
                                layer = LayerType.UI,
                                title = "MoviesActivity: обновление списка",
                                details = "Данные получены в UI через MoviesConsumer на потоке ${Thread.currentThread().name}",
                                payloadPreview = "Отрисовка карточек: ${foundMovies.size}"
                            )

                            if (foundMovies.isNotEmpty()) {
                                movies.clear()
                                movies.addAll(foundMovies)
                                adapter.notifyDataSetChanged()
                                showMessage("", "")
                            } else {
                                showMessage("Ничего не найдено", "")
                            }
                        }
                    }
                })
            }
        }

        // Подписываюсь на события монитора слоев, чтобы оживлять HUD при демонстрации в портфолио
        ArchitectureFlowMonitor.addListener(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        ArchitectureFlowMonitor.removeListener(this)
    }

    override fun onStepAdded(step: FlowStep) {
        runOnUiThread {
            tvHudStatus.text = "${step.layer.displayName}: ${step.title}"
            btnOpenFlowLog.text = "📋 Лог (${ArchitectureFlowMonitor.getHistory().size})"

            when (step.layer) {
                LayerType.UI -> pillUi.setBackgroundColor(Color.parseColor(LayerType.UI.colorHex))
                LayerType.DOMAIN -> pillDomain.setBackgroundColor(Color.parseColor(LayerType.DOMAIN.colorHex))
                LayerType.DATA -> pillData.setBackgroundColor(Color.parseColor(LayerType.DATA.colorHex))
                LayerType.MAPPING -> pillMapping.setBackgroundColor(Color.parseColor(LayerType.MAPPING.colorHex))
            }
        }
    }

    override fun onFlowCleared() {
        runOnUiThread {
            btnOpenFlowLog.text = "📋 Лог (0)"
            tvHudStatus.text = "Готово к поиску..."
            resetHudPills()
        }
    }

    private fun resetHudPills() {
        val dimColor = Color.parseColor("#313244")
        pillUi.setBackgroundColor(dimColor)
        pillDomain.setBackgroundColor(dimColor)
        pillData.setBackgroundColor(dimColor)
        pillMapping.setBackgroundColor(dimColor)
    }

    /**
     * Моя функция-помощник: показывает сообщение на экране, очищает список при ошибке и выводит Toast.
     */
    private fun showMessage(text: String, additionalMessage: String) {
        if (text.isNotEmpty()) {
            placeholderMessage.visibility = View.VISIBLE
            placeholderMessage.text = text
            movies.clear()
            adapter.notifyDataSetChanged()

            if (additionalMessage.isNotEmpty()) {
                Toast.makeText(applicationContext, additionalMessage, Toast.LENGTH_LONG).show()
            }
        } else {
            placeholderMessage.visibility = View.GONE
        }
    }
}

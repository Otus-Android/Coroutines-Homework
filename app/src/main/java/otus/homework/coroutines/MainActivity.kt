package otus.homework.coroutines

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class MainActivity : AppCompatActivity() {

    val catsViewModel: CatsViewModel by lazy {
        ViewModelProvider(this, CatsViewModel.factory(diContainer.service))[CatsViewModel::class.java]
    }

    private val diContainer = DiContainer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val view = layoutInflater.inflate(R.layout.activity_main, null) as CatsView
        setContentView(view)

        view.viewModel = catsViewModel
        catsViewModel.result.observe(this) {
            view.render(it)
        }
    }
}
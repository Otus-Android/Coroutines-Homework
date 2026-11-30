package otus.homework.coroutines

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException

class CatsPresenter(
    private val catsService: CatsService,
    private val presenterScope: PresenterScope
) {
    private var _catsView: ICatsView? = null

    private val exceptionHandler = CoroutineExceptionHandler { _, ex ->
        val toastText = when (ex) {
            is SocketTimeoutException -> "Не удалось получить ответ от сервером"
            else -> {
                CrashMonitor.trackWarning()
                ex.message ?: "Неизвестная ошибка"
            }
        }

        _catsView?.showToast(toastText)
    }

    fun onInitComplete() {
        presenterScope.launch(exceptionHandler) {
            val fact = async { catsService.getCatFact() }
            val images = async { catsService.getCatImage() }
            val catInfo = mapToCatInfo(fact.await(), images.await().firstOrNull())

            _catsView?.populate(catInfo)
        }
    }

    fun attachView(catsView: ICatsView) {
        _catsView = catsView
    }

    fun detachView() {
        _catsView = null
    }

    fun scopeCancelChildren() {
        presenterScope.cancelChildren()
    }
}

data class CatInfo(
    val fact: String,
    val imageURL: String?
)

fun mapToCatInfo(fact: Fact, catImage: CatImage?): CatInfo {
    return CatInfo(
        fact = fact.fact,
        imageURL = catImage?.url
    )
}
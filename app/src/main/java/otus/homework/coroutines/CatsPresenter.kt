package otus.homework.coroutines

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.Socket
import java.net.SocketTimeoutException
import kotlin.coroutines.coroutineContext

class CatsPresenter(
    private val catsService: CatsService,
    private val presenterScope: PresenterScope
) {
    private var _catsView: ICatsView? = null

    fun onInitComplete() {
        presenterScope.launch(CoroutineExceptionHandler { ctx, ex ->


            val toastText = when (ex) {
                is SocketTimeoutException -> "Не удалось получить ответ от сервером"
                else -> {
                    CrashMonitor.trackWarning()
                    ex.message ?: "Неизвестная ошибка"
                }
            }

            _catsView?.showToast(toastText)
        }) {
            val fact = catsService.getCatFact()
            _catsView?.populate(fact)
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
package otus.homework.coroutines

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException

class CatsViewModel(
    private val catsService: CatsService
): ViewModel() {

    private var _result = MutableLiveData<Result<CatInfo>>()
    val result: LiveData<Result<CatInfo>> = _result

    private val exceptionHandler = CoroutineExceptionHandler { _, ex ->
        val errText = when (ex) {
            is SocketTimeoutException -> "Не удалось получить ответ от сервером"
            else -> {
                CrashMonitor.trackWarning()
                ex.message ?: "Неизвестная ошибка"
            }
        }

        _result.value = Result.Error(errText)
    }

    init {
        fetchCatInfo()
    }

    fun fetchCatInfo() {
        viewModelScope.launch(exceptionHandler) {
            val fact = async { catsService.getCatFact() }
            val images = async { catsService.getCatImage() }
            val catInfo = mapToCatInfo(fact.await(), images.await().firstOrNull())

            _result.value = Result.Success(catInfo)
        }
    }

    companion object {
        fun factory(catsService: CatsService) = viewModelFactory {
            initializer { CatsViewModel(catsService) }
        }
    }
}

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}
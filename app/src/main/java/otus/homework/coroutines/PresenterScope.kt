package otus.homework.coroutines

import android.widget.Toast
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import java.net.SocketTimeoutException

class PresenterScope: CoroutineScope {
    override val coroutineContext = Dispatchers.Main + SupervisorJob() + CoroutineName("CatsCoroutine")

    fun cancelChildren() {
        coroutineContext.cancelChildren()
    }

}
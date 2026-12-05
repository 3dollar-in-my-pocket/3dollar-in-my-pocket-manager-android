package app.threedollars.common.ui

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext


@Composable
fun DoubleBackExitHandler(
    intervalMs: Long = 3000L,
    message: String = "한번 더 누르면 앱이 종료됩니다.",
) {
    val context = LocalContext.current
    val lastBackTime = rememberSaveable { mutableLongStateOf(0L) }

    BackHandler {
        val now = System.currentTimeMillis()
        if (now - lastBackTime.longValue > intervalMs) {
            lastBackTime.longValue = now
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        } else {
            (context as? Activity)?.finishAndRemoveTask()
        }
    }
}
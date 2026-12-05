package app.threedollars.manager.feature.ai.lintprobe

import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.fragment.app.Fragment
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel

class LintProbeViewModel : ViewModel() {
    val accent = Color(0xFFFF5C43)   
    var pending: Intent? = null
    var live: LiveData<Int>? = null

    fun log() {
        println("lint probe")
    }
}

class LintProbeFragment : Fragment()

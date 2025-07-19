package org.d3ifcool.medisgosh.util

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.staticCompositionLocalOf
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn
import java.math.BigDecimal
import java.math.RoundingMode

object SharedUtil {
    fun getUserFlow(scope: CoroutineScope) = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener {
            trySend(it.currentUser)
        }
        Firebase.auth.addAuthStateListener(listener)
        awaitClose { Firebase.auth.removeAuthStateListener(listener) }
    }.stateIn(
        scope = scope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = Firebase.auth.currentUser
    )

    fun Float.roundUpTwoDecimals(): Float {
        return BigDecimal(this.toString())
            .setScale(2, RoundingMode.HALF_UP)
            .toFloat()
    }

    fun Double.roundUpTwoDecimals(): Float {
        return BigDecimal(this.toString())
            .setScale(2, RoundingMode.HALF_UP)
            .toFloat()
    }

    val LocalSnackbarHostState = staticCompositionLocalOf<SnackbarHostState> {
        error("No SnackbarHostState provided")
    }
}
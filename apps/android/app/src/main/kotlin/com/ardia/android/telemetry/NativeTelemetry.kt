package com.ardia.android.telemetry

import android.app.Application
import com.ardia.android.core.CoreStore
import kotlinx.coroutines.CoroutineScope

object NativeTelemetry {
    fun start(application: Application, store: CoreStore, scope: CoroutineScope) {
        application.deleteSharedPreferences("ardia-native-telemetry")
    }

    fun reportFirstFrame() = Unit

    fun count(field: Counted) = Unit

    fun countPublic(field: Counted?, isPrivate: Boolean) = Unit

    fun window(): Long? = null

    fun countIn(field: Counted, window: Long?) = Unit
}

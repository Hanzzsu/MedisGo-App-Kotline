package org.d3ifcool.medisgo

import android.app.Application
import android.util.Log
import com.midtrans.sdk.corekit.models.snap.TransactionResult
import com.midtrans.sdk.uikit.SdkUIFlowBuilder
import org.osmdroid.config.Configuration
import org.osmdroid.library.BuildConfig
import java.io.File

class UserApp: Application() {
    override fun onCreate() {
        super.onCreate()
        Configuration.getInstance().apply {
            setUserAgentValue("MedisGo/1.0")

            // Set cache directory
            osmdroidBasePath = getExternalFilesDir(null) ?: filesDir
            osmdroidTileCache = File(osmdroidBasePath, "osmdroid/tiles")

            // Create cache directory if it doesn't exist
            if (!osmdroidTileCache.exists()) {
                osmdroidTileCache.mkdirs()
            }
        }
        SdkUIFlowBuilder.init()
            .setClientKey("SB-Mid-client-uB8y8kj9A-53UYgx")
            .setContext(this)
            .setTransactionFinishedCallback { result ->
                when {
                    result.response != null -> {
                        when (result.status) {
                            TransactionResult.STATUS_SUCCESS -> {
                                Log.d("Midtrans", "Sukses: ${result.response.transactionId}")
                            }
                            TransactionResult.STATUS_PENDING -> {
                                Log.d("Midtrans", "Pending: ${result.response.transactionId}")
                            }
                            TransactionResult.STATUS_FAILED -> {
                                Log.e("Midtrans", "Gagal: ${result.response.statusMessage}")
                            }
                        }
                    }
                    result.isTransactionCanceled -> {
                        Log.w("Midtrans", "Dibatalkan oleh user.")
                    }
                    else -> {
                        Log.e("Midtrans", "Transaksi gagal tanpa response.")
                    }
                }
            }
                .setMerchantBaseUrl("https://medisgo.vercel.app")
            .enableLog(true)
            .buildSDK()
    }
}
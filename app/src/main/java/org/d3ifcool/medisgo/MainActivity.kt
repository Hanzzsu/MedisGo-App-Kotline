package org.d3ifcool.medisgo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.abidzakly.essentials.geolocation.NominatimHelperClient
import com.firebase.ui.auth.AuthUI
import com.midtrans.sdk.corekit.core.MidtransSDK
import org.d3ifcool.medisgo.network.ApiService
import org.d3ifcool.medisgo.ui.app.ClientApp
import org.d3ifcool.medisgosh.ui.theme.MedisGoShTheme


class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val api = ApiService.service
        val midtransSDK = MidtransSDK.getInstance()
        val authUi = AuthUI.getInstance()
        val nominatimHelper = NominatimHelperClient(this)
        setContent {
            val navController = rememberNavController()

            MedisGoShTheme {
                ClientApp(
                    context = this,
                    api = api,
                    midtransSDK = midtransSDK,
                    navController = navController,
                    authUi = authUi,
                    nominatimHelper = nominatimHelper,
                )
            }
        }
    }
}

/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package br.edu.utfpr.semexeai.presentation

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.wear.compose.material.MaterialTheme
import br.edu.utfpr.semexeai.presentation.ui.MotionViewModel
import br.edu.utfpr.semexeai.presentation.ui.SeMexeAiScreen
import kotlin.math.sqrt

class MainActivity: ComponentActivity() {
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var heartRateSensor: Sensor? = null
    private var listener: SensorEventListener? = null
    private val motionViewModel = MotionViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        if(ContextCompat.checkSelfPermission(this, android.Manifest.permission.BODY_SENSORS)
            != PackageManager.PERMISSION_GRANTED
        ){
            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.BODY_SENSORS), 1)
        }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        heartRateSensor = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)

        setContent {
            val context = this
            val mensagem by remember { motionViewModel.mensagem }
            val ativo by remember { motionViewModel.ativo }
            val batimentos by remember { motionViewModel.batimentos }

            LaunchedEffect(ativo) {
                if (ativo) {
                    val sensorListener = object : SensorEventListener {
                        override fun onSensorChanged(event: SensorEvent) {
                            when (event.sensor.type) {
                                Sensor.TYPE_ACCELEROMETER -> {
                                    val mod = sqrt( //gambiarra pra testar no emulador, usando o Extended Controls
                                        (event.values[0] * event.values[0] +
                                                event.values[1] * event.values[1] +
                                                event.values[2] * event.values[2]).toDouble()
                                    )
                                    motionViewModel.onMovement(mod)
                                }
                                Sensor.TYPE_HEART_RATE -> {
                                    event.values.firstOrNull()?.let {
                                        motionViewModel.onHeartRate(it)
                                    }
                                }
                            }
                        }

                        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                    }

                    listener = sensorListener
                    accelerometer?.let {
                        sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_NORMAL)
                    }
                    heartRateSensor?.let {
                        sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_NORMAL)
                    }
                }
            }

            DisposableEffect(ativo) {
                onDispose {
                    listener?.let {
                        sensorManager.unregisterListener(it)
                    }
                }
            }

            MaterialTheme {
                SeMexeAiScreen(mensagem = mensagem, ativo = ativo, batimentos = batimentos) {
                    if (!ativo) motionViewModel.start(context)
                    else motionViewModel.stop(context)
                }
            }
        }
    }
}
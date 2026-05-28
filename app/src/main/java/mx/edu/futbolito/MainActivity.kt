package mx.edu.futbolito

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private var accelX by mutableStateOf(0f)
    private var accelY by mutableStateOf(0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager =
            getSystemService(Context.SENSOR_SERVICE)
                    as SensorManager

        accelerometer =
            sensorManager.getDefaultSensor(
                Sensor.TYPE_ACCELEROMETER
            )

        setContent {
            JuegoScreen(accelX, accelY)
        }
    }

    override fun onResume() {
        super.onResume()

        accelerometer?.also {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {

        event?.let {

            accelX = it.values[0]
            accelY = it.values[1]
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }
}

@Composable
fun JuegoScreen(accelX: Float, accelY: Float) {

    var ballX by remember { mutableStateOf(500f) }
    var ballY by remember { mutableStateOf(1000f) }

    var scoreTop by remember { mutableStateOf(0) }
    var scoreBottom by remember { mutableStateOf(0) }

    val speed = 10f
    val ballRadius = 35f

    // Tamaño pantalla aproximado
    val screenWidth = 1080f
    val screenHeight = 2200f

    // PORTERÍAS CENTRADAS
    val goalLeft = 350f
    val goalRight = 730f

    LaunchedEffect(accelX, accelY) {

        while (true) {

            // Movimiento
            ballX += -accelX * speed
            ballY += accelY * speed

            // ---------- REBOTES LATERALES ----------

            if (ballX <= ballRadius) {
                ballX = ballRadius
            }

            if (ballX >= screenWidth - ballRadius) {
                ballX = screenWidth - ballRadius
            }

            // ---------- PORTERÍA SUPERIOR ----------

            if (ballY <= ballRadius) {

                // ¿Entró gol?
                if (ballX in goalLeft..goalRight) {

                    scoreBottom++

                    // Reiniciar pelota
                    ballX = screenWidth / 2
                    ballY = screenHeight / 2

                } else {

                    // Rebote normal
                    ballY = ballRadius
                }
            }

            // ---------- PORTERÍA INFERIOR ----------

            if (ballY >= screenHeight - ballRadius) {

                // ¿Entró gol?
                if (ballX in goalLeft..goalRight) {

                    scoreTop++

                    // Reiniciar pelota
                    ballX = screenWidth / 2
                    ballY = screenHeight / 2

                } else {

                    // Rebote normal
                    ballY = screenHeight - ballRadius
                }
            }

            delay(16)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // Fondo cancha
        Image(
            painter = painterResource(id = R.drawable.futbolito),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Canvas
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            // ---------- PORTERÍA ARRIBA ----------

            drawRect(
                color = Color.Red,
                topLeft = Offset(goalLeft, 0f),
                size = Size(
                    goalRight - goalLeft,
                    20f
                )
            )

            // ---------- PORTERÍA ABAJO ----------

            drawRect(
                color = Color.Blue,
                topLeft = Offset(
                    goalLeft,
                    screenHeight - 20f
                ),
                size = Size(
                    goalRight - goalLeft,
                    20f
                )
            )

            // ---------- PELOTA ----------

            drawCircle(
                color = Color.White,
                radius = ballRadius,
                center = Offset(ballX, ballY)
            )
        }

        // ---------- MARCADOR ----------

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            // Marcador izquierdo
            Text(
                text = "RED\n$scoreTop",
                color = Color.Green,
                fontSize = 28.sp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 10.dp)
            )

            // Marcador derecho
            Text(
                text = "BLUE\n$scoreBottom",
                color = Color.Green,
                fontSize = 28.sp,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
            )
        }
    }
}

package ca.georgebrown.comp3074.zuheb_mohamud.sensorlab

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ca.georgebrown.comp3074.zuheb_mohamud.sensorlab.ui.theme.SensorLabTheme

// The activity is also the SensorEventListener, so the SensorManager
// calls onSensorChanged()/onAccuracyChanged() on this class directly.
class MainActivity : ComponentActivity(), SensorEventListener {

    // System service that gives access to the device's hardware sensors.
    // lateinit because it can only be fetched once the activity exists (in onCreate).
    private lateinit var sensorManager: SensorManager

    // Nullable because a device may not have these sensors at all.
    // getDefaultSensor() returns null when the sensor is missing.
    private var temperatureSensor: Sensor? = null
    private var gyroscopeSensor: Sensor? = null

    // Compose state: when any of these values change, the UI that reads
    // them recomposes (redraws) automatically.
    // temperature stays null until the first reading arrives.
    private var temperature by mutableStateOf<Float?>(null)
    private var gyroX by mutableStateOf(0f)
    private var gyroY by mutableStateOf(0f)
    private var gyroZ by mutableStateOf(0f)
    private var temperatureAvailable by mutableStateOf(false)
    private var gyroscopeAvailable by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Get the SensorManager from the system.
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        // Ask for each sensor. These are null if the hardware doesn't exist.
        temperatureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)
        gyroscopeSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        // Remember which sensors exist so the UI can show a message instead of data.
        temperatureAvailable = temperatureSensor != null
        gyroscopeAvailable = gyroscopeSensor != null

        // Build the UI with Compose, using the project's generated theme.
        setContent {
            SensorLabTheme {
                SensorScreen(
                    temperatureAvailable = temperatureAvailable,
                    temperature = temperature,
                    gyroscopeAvailable = gyroscopeAvailable,
                    gyroX = gyroX,
                    gyroY = gyroY,
                    gyroZ = gyroZ,
                    // Extension: Reset sets the gyroscope values back to 0
                    // until the next sensor event overwrites them.
                    onResetGyroscope = {
                        gyroX = 0f
                        gyroY = 0f
                        gyroZ = 0f
                    }
                )
            }
        }
    }

    // Start listening when the app is visible. The ?.let only runs if the
    // sensor is not null, so a missing sensor is simply skipped (no crash).
    override fun onResume() {
        super.onResume()
        temperatureSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        gyroscopeSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    // Stop listening when the app goes to the background to save battery.
    // This unregisters this listener from every sensor at once.
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    // Called by the system every time a registered sensor has a new reading.
    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            // Ambient temperature has one value: degrees Celsius.
            Sensor.TYPE_AMBIENT_TEMPERATURE -> {
                temperature = event.values[0]
            }
            // Gyroscope has three values: rotation speed (rad/s) around the X, Y and Z axes.
            Sensor.TYPE_GYROSCOPE -> {
                gyroX = event.values[0]
                gyroY = event.values[1]
                gyroZ = event.values[2]
            }
        }
    }

    // Required by SensorEventListener, but this app doesn't need to react
    // when a sensor's accuracy changes, so it is left empty.
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }
}

// Main screen: a Scaffold (handles system bar padding) with a Column
// that stacks the title and the two sensor cards vertically.
@Composable
fun SensorScreen(
    temperatureAvailable: Boolean,
    temperature: Float?,
    gyroscopeAvailable: Boolean,
    gyroX: Float,
    gyroY: Float,
    gyroZ: Float,
    onResetGyroscope: () -> Unit
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Android Sensor Monitor",
                style = MaterialTheme.typography.headlineMedium
            )
            TemperatureCard(available = temperatureAvailable, temperature = temperature)
            GyroscopeCard(
                available = gyroscopeAvailable,
                x = gyroX,
                y = gyroY,
                z = gyroZ,
                onReset = onResetGyroscope
            )
        }
    }
}

// Shows one of three messages: sensor missing, no reading yet, or the value.
@Composable
fun TemperatureCard(available: Boolean, temperature: Float?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Ambient Temperature", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            val text = when {
                !available -> "Temperature sensor is not available."
                temperature == null -> "Waiting for sensor reading..."
                else -> "%.1f °C".format(temperature)
            }
            Text(text = text)
        }
    }
}

// Shows the X/Y/Z rotation rates, or a message if there is no gyroscope.
// The Reset button only appears when the gyroscope exists.
@Composable
fun GyroscopeCard(available: Boolean, x: Float, y: Float, z: Float, onReset: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Gyroscope", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            if (!available) {
                Text(text = "Gyroscope is not available.")
            } else {
                Text(text = "X: %.3f rad/s".format(x))
                Text(text = "Y: %.3f rad/s".format(y))
                Text(text = "Z: %.3f rad/s".format(z))
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onReset) {
                    Text(text = "Reset")
                }
            }
        }
    }
}

// Preview for Android Studio's design view, using sample values.
@Preview(showBackground = true)
@Composable
fun SensorScreenPreview() {
    SensorLabTheme {
        SensorScreen(
            temperatureAvailable = true,
            temperature = 22.5f,
            gyroscopeAvailable = true,
            gyroX = 0.012f,
            gyroY = -0.034f,
            gyroZ = 0.005f,
            onResetGyroscope = {}
        )
    }
}

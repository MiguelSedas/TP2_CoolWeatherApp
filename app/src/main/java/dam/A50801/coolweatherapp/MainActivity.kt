package dam.A50801.coolweatherapp

import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import java.io.InputStreamReader
import java.net.URL

class MainActivity : AppCompatActivity() {

    private var day = true

    // Coordenadas padrão — Lisboa
    private var currentLat = 38.076f
    private var currentLon = -9.12f

    override fun onCreate(savedInstanceState: Bundle?) {

        // Aplicar tema antes do super.onCreate()
        when (resources.configuration.orientation) {
            Configuration.ORIENTATION_PORTRAIT -> {
                if (day) setTheme(R.style.Theme_Day)
                else setTheme(R.style.Theme_Night)
            }
            Configuration.ORIENTATION_LANDSCAPE -> {
                if (day) setTheme(R.style.Theme_Day_Land)
                else setTheme(R.style.Theme_Night_Land)
            }
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        // Preencher os campos com as coordenadas padrão de Lisboa
        val latInput = findViewById<EditText>(R.id.latitudeInput)
        val lonInput = findViewById<EditText>(R.id.longitudeInput)
        latInput.setText(currentLat.toString())
        lonInput.setText(currentLon.toString())

    // Carregar dados ao iniciar a app
        fetchWeatherData(currentLat, currentLon).start()

        // Botão de atualizar
        val updateButton = findViewById<Button>(R.id.updateButton)
        updateButton.setOnClickListener {
            val lat = latInput.text.toString().toFloatOrNull() ?: currentLat
            val lon = lonInput.text.toString().toFloatOrNull() ?: currentLon

            currentLat = lat
            currentLon = lon

            fetchWeatherData(lat, lon).start()
        }
    }

    private fun fetchWeatherData(lat: Float, lon: Float): Thread {
        return Thread {
            try {
                val weather = weatherAPICall(lat, lon)
                updateUI(weather)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun weatherAPICall(lat: Float, lon: Float): WeatherData {
        val reqString = buildString {
            append("https://api.open-meteo.com/v1/forecast?")
            append("latitude=${lat}&longitude=${lon}&")
            append("current_weather=true&")
            append("hourly=temperature_2m,weathercode,pressure_msl,windspeed_10m&")
            append("daily=sunrise,sunset&")
            append("timezone=auto")
        }
        val url = URL(reqString)
        url.openStream().use {
            return Gson().fromJson(InputStreamReader(it, "UTF-8"), WeatherData::class.java)
        }
    }

    private fun isDaytime(currentTime: String, sunrise: String, sunset: String): Boolean {
        // Extrair apenas HH:MM de cada string "2026-03-22T13:30"
        val currentParts = currentTime.split("T")[1].split(":")
        val currentMinutes = currentParts[0].toInt() * 60 + currentParts[1].toInt()

        val sunriseParts = sunrise.split("T")[1].split(":")
        val sunriseMinutes = sunriseParts[0].toInt() * 60 + sunriseParts[1].toInt()

        val sunsetParts = sunset.split("T")[1].split(":")
        val sunsetMinutes = sunsetParts[0].toInt() * 60 + sunsetParts[1].toInt()

        return currentMinutes in sunriseMinutes..sunsetMinutes
    }

    private fun updateUI(request: WeatherData) {
        runOnUiThread {

            // Calcular se é dia ou noite
            day = isDaytime(
                request.current_weather.time,
                request.daily.sunrise[0],
                request.daily.sunset[0]
            )

            // Atualizar o fundo dinamicamente
            val container = findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.container)
            val bgRes = when (resources.configuration.orientation) {
                Configuration.ORIENTATION_LANDSCAPE -> {
                    if (day) R.drawable.sunny_bg_land else R.drawable.night_bg_land
                }
                else -> {
                    if (day) R.drawable.sunny_bg else R.drawable.night_bg
                }
            }
            container.setBackgroundResource(bgRes)

            // Atualizar os TextViews com os dados da API
            val temperature = findViewById<TextView>(R.id.temperatureValue)
            val pressure = findViewById<TextView>(R.id.pressureValue)
            val windSpeed = findViewById<TextView>(R.id.windSpeedValue)
            val windDirection = findViewById<TextView>(R.id.windDirectionValue)
            val time = findViewById<TextView>(R.id.timeValue)
            val weatherImage = findViewById<ImageView>(R.id.weatherImage)

            temperature.text = "${request.current_weather.temperature} °C"
            pressure.text = "${request.hourly.pressure_msl[12]}"
            windSpeed.text = "${request.current_weather.windspeed} km/h"
            windDirection.text = "${request.current_weather.winddirection}°"
            time.text = request.current_weather.time

            // Obter o ícone correspondente ao código meteorológico
            val weatherMap = getWeatherCodeMap()
            val wCode = weatherMap[request.current_weather.weathercode]
            val wImage = when (wCode) {
                WMO_WeatherCode.CLEAR_SKY,
                WMO_WeatherCode.MAINLY_CLEAR,
                WMO_WeatherCode.PARTLY_CLOUDY -> if (day) wCode.image + "day" else wCode.image + "night"
                else -> wCode?.image
            }

            // Atualizar o ícone do tempo
            val resID = resources.getIdentifier(wImage, "drawable", packageName)
            if (resID != 0) {
                weatherImage.setImageResource(resID)
            }

            // Mudar a cor do ícone consoante dia/noite
            if (day) {
                weatherImage.setColorFilter(null) // cor original (preto)
            } else {
                weatherImage.setColorFilter(
                    android.graphics.Color.WHITE,
                    android.graphics.PorterDuff.Mode.SRC_IN
                )
            }
        }
    }
}
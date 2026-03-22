package dam.A50801.coolweatherapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.res.Configuration

class MainActivity : AppCompatActivity() {

    /**
     * Variavel que indica se o tema é dia ou noite
     */
    private val day = false

    /**
     * Método que é chamado quando a activity é criada
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        // O tema DEVE ser aplicado ANTES do super.onCreate()
        /**
         *
         */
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
    }
}
package edu.pe.cibertec.libromundo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import edu.pe.cibertec.libromundo.ui.screen.LibroMundoScreen
import edu.pe.cibertec.libromundo.ui.theme.LibroMundoTheme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LibroMundoTheme {
                LibroMundoScreen()
            }
        }
    }
}
package ca.georgebrown.comp3074.zuheb_mohamud.webservicecontacts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ca.georgebrown.comp3074.zuheb_mohamud.webservicecontacts.ui.theme.WebServiceContactsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WebServiceContactsTheme {
                // the whole app (list + details) lives in here now
                ContactApp()
            }
        }
    }
}

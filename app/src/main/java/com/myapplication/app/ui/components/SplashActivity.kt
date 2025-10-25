package com.myapplication.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myapplication.app.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyApplicationTheme {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    var startTransition by remember { mutableStateOf(false) }
                    val scope = rememberCoroutineScope()

                    Image(
                        painter = painterResource(id = R.drawable.ion_particle),
                        contentDescription = "Logo Splash",
                        modifier = Modifier.size(160.dp)
                    )

                    // Lanzar transición a MainActivity después de 2.5s
                    LaunchedEffect(Unit) {
                        scope.launch {
                            delay(2500)
                            startTransition = true
                            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                            finish() // cerrar splash
                        }
                    }
                }
            }
        }
    }
}

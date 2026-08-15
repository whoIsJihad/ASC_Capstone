package com.capstone.studentside

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.capstone.studentside.ui.navigation.AppNavHost
import com.capstone.studentside.ui.theme.StudentSideTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as StudentSideApp).container

        setContent {
            StudentSideTheme {
                AppNavHost(container = container)
            }
        }
    }
}

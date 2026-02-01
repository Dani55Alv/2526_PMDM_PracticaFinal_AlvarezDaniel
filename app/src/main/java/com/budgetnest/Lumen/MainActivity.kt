package com.budgetnest.Lumen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.budgetnest.Lumen.presentation.ui.navigation.AppNavigation
import com.budgetnest.Lumen.presentation.ui.navigation.BasicNavigationWrapper
import com.budgetnest.Lumen.presentation.ui.theme.My_app_LumenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            My_app_LumenTheme {
               //BasicNavigationWrapper()
                AppNavigation()

            }
        }
    }
}


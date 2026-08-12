package vn.ictu.mobile.chapter1

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import vn.ictu.mobile.ui.theme.MobileProgrammingDemoTheme
import vn.ictu.mobile.ui.theme.TextPrimary

/** Màn hình nhập môn giữ tối giản để khớp luồng đọc MainActivity trong Chương 1. */
class Chapter1FirstAppActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MobileProgrammingDemoTheme {
                Greeting(name = "World")
            }
        }
        Log.i("Chapter1FirstApp", "Displayed Hello World")
    }
}

@Composable
fun Greeting(name: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = greetingText(name),
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

fun greetingText(name: String): String =
    if (name.isBlank()) "Hello Android" else "Hello ${name.trim()}"

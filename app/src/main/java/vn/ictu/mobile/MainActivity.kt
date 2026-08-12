package vn.ictu.mobile

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val fullNameInput = findViewById<EditText>(R.id.fullNameInput)
        val studentIdInput = findViewById<EditText>(R.id.studentIdInput)
        val statusText = findViewById<TextView>(R.id.statusText)
        val saveButton = findViewById<Button>(R.id.saveButton)
        saveButton.setOnClickListener {
            val fullName = fullNameInput.text.toString().trim()
            val studentId = studentIdInput.text.toString().trim()
            statusText.text = if (fullName.isEmpty() || studentId.isEmpty()) {
                getString(R.string.profile_status_missing)
            } else {
                getString(R.string.profile_status_saved, studentId, fullName)
            }
        }
    }
}

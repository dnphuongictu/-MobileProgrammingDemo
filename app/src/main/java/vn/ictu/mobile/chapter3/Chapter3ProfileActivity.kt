package vn.ictu.mobile.chapter3

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.ComponentActivity
import vn.ictu.mobile.R

class Chapter3ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val fullNameInput = findViewById<EditText>(R.id.fullNameInput)
        val studentIdInput = findViewById<EditText>(R.id.studentIdInput)
        val statusText = findViewById<TextView>(R.id.statusText)
        val saveButton = findViewById<Button>(R.id.saveButton)

        saveButton.setOnClickListener {
            statusText.text = when (
                val result = validateProfile(
                    fullNameInput.text?.toString(),
                    studentIdInput.text?.toString()
                )
            ) {
                is ProfileValidationResult.Valid -> getString(
                    R.string.profile_status_saved,
                    result.profile.normalizedId,
                    result.profile.fullName
                )
                ProfileValidationResult.MissingName ->
                    getString(R.string.profile_status_missing_name)
                ProfileValidationResult.MissingStudentId ->
                    getString(R.string.profile_status_missing_student_id)
                is ProfileValidationResult.InvalidStudentId ->
                    getString(R.string.profile_status_invalid_id, result.rawValue)
            }
        }
    }
}

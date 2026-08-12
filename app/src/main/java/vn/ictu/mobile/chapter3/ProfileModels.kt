package vn.ictu.mobile.chapter3

data class StudentProfile(
    val fullName: String,
    val studentId: String,
    val email: String? = null,
    val creditCount: Int = 0
) {
    val normalizedId: String = studentId.trim().uppercase()
    fun displayLine(): String = "$normalizedId - ${fullName.trim()}"
    fun contactLine(): String = email?.takeIf { it.isNotBlank() } ?: "Chưa có email"
}

sealed interface ProfileValidationResult {
    data class Valid(val profile: StudentProfile) : ProfileValidationResult
    data object MissingName : ProfileValidationResult
    data object MissingStudentId : ProfileValidationResult
    data class InvalidStudentId(val rawValue: String) : ProfileValidationResult
}

fun validateProfile(fullName: String?, studentId: String?): ProfileValidationResult {
    val safeName = fullName?.trim().orEmpty()
    val safeStudentId = studentId?.trim().orEmpty()
    if (safeName.isEmpty()) return ProfileValidationResult.MissingName
    if (safeStudentId.isEmpty()) return ProfileValidationResult.MissingStudentId
    val studentIdPattern = Regex("^[A-Z]{3}\\d{9}$")
    val normalizedId = safeStudentId.uppercase()
    if (!studentIdPattern.matches(normalizedId)) {
        return ProfileValidationResult.InvalidStudentId(safeStudentId)
    }
    return ProfileValidationResult.Valid(StudentProfile(safeName, normalizedId, creditCount = 3))
}

fun ProfileValidationResult.statusMessage(): String = when (this) {
    is ProfileValidationResult.Valid -> "Đã lưu hồ sơ: ${profile.displayLine()}"
    ProfileValidationResult.MissingName -> "Cần nhập họ tên"
    ProfileValidationResult.MissingStudentId -> "Cần nhập mã sinh viên"
    is ProfileValidationResult.InvalidStudentId -> "Mã sinh viên không hợp lệ: $rawValue"
}

fun List<StudentProfile>.ictuStudents(): List<StudentProfile> =
    filter { it.normalizedId.startsWith("DTC") }.sortedBy { it.fullName }

fun List<StudentProfile>.displayLines(keyword: String): List<String> =
    filter { it.fullName.contains(keyword, true) || it.normalizedId.contains(keyword, true) }
        .sortedBy { it.normalizedId }.map { it.displayLine() }

fun addProfile(
    profiles: List<StudentProfile>,
    newProfile: StudentProfile
): List<StudentProfile> = profiles + newProfile

fun removeProfile(
    profiles: List<StudentProfile>,
    studentId: String
): List<StudentProfile> =
    profiles.filter { it.normalizedId != studentId.uppercase() }

fun updateCreditCount(
    profiles: List<StudentProfile>,
    studentId: String,
    newCreditCount: Int
): List<StudentProfile> =
    profiles.map { profile ->
        if (profile.normalizedId == studentId.uppercase()) {
            profile.copy(creditCount = newCreditCount)
        } else {
            profile
        }
    }

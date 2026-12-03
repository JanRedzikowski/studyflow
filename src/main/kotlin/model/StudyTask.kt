package model

data class StudyTask (
    var id: Int,
    var title: String,
    var isCompleted: Boolean = false
)
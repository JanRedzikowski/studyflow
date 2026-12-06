package model

// A link lets one task belong to several modules.
data class TaskModuleLink(
    val id: Int,
    var taskId: Int,
    var moduleId: Int
)

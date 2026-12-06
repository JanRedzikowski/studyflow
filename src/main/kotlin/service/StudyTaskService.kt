package service

import model.StudyTask

class StudyTaskService {

    private val tasks = ArrayList<StudyTask>()
    private var nextId = 0

    fun addTask(title: String): StudyTask {
        require(title.isNotBlank()) {
            "Task title cannot be empty"
        }

        val task = StudyTask(nextId++, title.trim())
        tasks.add(task)
        return task
    }

    fun getTasks(): List<StudyTask> {
        return tasks.toList()
    }

    fun getTask(id: Int): StudyTask? {
        return tasks.find { it.id == id }
    }

    fun updateTask(id: Int, title: String): Boolean {
        require(title.isNotBlank()) {
            "Task title cannot be empty"
        }

        val task = tasks.find { it.id == id }
            ?: return false

        task.title = title.trim()
        return true
    }

    fun completeTask(id: Int): Boolean {
        val task = tasks.find { it.id == id }
            ?: return false

        task.isCompleted = true
        return true
    }

    // Allows tasks to be marked completed or changed back to pending.
    fun setCompleted(id: Int, completed: Boolean): Boolean {
        val task = getTask(id) ?: return false
        task.isCompleted = completed
        return true
    }

    fun deleteTask(id: Int): Boolean {
        return tasks.removeIf { it.id == id }
    }
}
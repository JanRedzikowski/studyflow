package service

import model.StudyModule
import model.TaskModuleLink

class StudyModuleService(private val taskService: StudyTaskService) {
    private val modules = ArrayList<StudyModule>()
    private val links = ArrayList<TaskModuleLink>()
    private var nextModuleId = 0
    private var nextLinkId = 0

    fun addModule(name: String): StudyModule {
        if (name.isBlank()) {
            throw IllegalArgumentException("Module name cannot be empty")
        }
        val module = StudyModule(nextModuleId++, name.trim())
        modules.add(module)
        return module
    }

    fun getModules(): List<StudyModule> = modules.toList()

    fun getModule(id: Int): StudyModule? = modules.find { it.id == id }

    fun updateModule(id: Int, name: String): Boolean {
        if (name.isBlank()) {
            throw IllegalArgumentException("Module name cannot be empty")
        }
        val module = getModule(id) ?: return false
        module.name = name.trim()
        return true
    }

    fun deleteModule(id: Int): Boolean {
        val module = getModule(id) ?: return false
        links.removeIf { it.moduleId == id }
        modules.remove(module)
        return true
    }

    // Create a task-to-module relationship.
    // Invalid IDs and duplicate assignments return null.
    fun addLink(taskId: Int, moduleId: Int): TaskModuleLink? {
        if (taskService.getTask(taskId) == null || getModule(moduleId) == null) return null
        if (links.any { it.taskId == taskId && it.moduleId == moduleId }) return null

        val link = TaskModuleLink(nextLinkId++, taskId, moduleId)
        links.add(link)
        return link
    }

    // Read all relationships.
    fun getLinks(): List<TaskModuleLink> = links.toList()

    // Update an existing relationship to a different task or module.
    fun updateLink(linkId: Int, taskId: Int, moduleId: Int): Boolean {
        val link = links.find { it.id == linkId } ?: return false
        if (taskService.getTask(taskId) == null || getModule(moduleId) == null) return false
        if (links.any { it.id != linkId && it.taskId == taskId && it.moduleId == moduleId }) return false

        link.taskId = taskId
        link.moduleId = moduleId
        return true
    }

    // Delete a relationship, without deleting the task or module.
    fun deleteLink(linkId: Int): Boolean = links.removeIf { it.id == linkId }

    // Also remove links when a task is deleted.
    fun removeLinksForTask(taskId: Int) {
        links.removeIf { it.taskId == taskId }
    }

    fun moduleReport(): String {
        if (modules.isEmpty()) return "No modules yet."
        return modules.joinToString("\n") { module ->
            val total = links.count { it.moduleId == module.id }
            module.name + ": " + total + " assigned task(s)"
        }
    }
}

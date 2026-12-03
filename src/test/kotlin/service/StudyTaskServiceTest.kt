
package service

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class StudyTaskServiceTest {

    @Test
    fun `adding a task increases the number of tasks`() {
        val service = StudyTaskService()

        service.addTask("Revise Kotlin")

        assertEquals(1, service.getTasks().size)
    }

    @Test
    fun `new tasks start incomplete`() {
        val service = StudyTaskService()

        val task = service.addTask("Finish assignment")

        assertFalse(task.isCompleted)
    }

    @Test
    fun `updating a task changes its title`() {
        val service = StudyTaskService()
        val task = service.addTask("Old title")

        val updated = service.updateTask(task.id, "New title")

        assertTrue(updated)
        assertEquals("New title", service.getTasks()[0].title)
    }

    @Test
    fun `completing a task changes its status`() {
        val service = StudyTaskService()
        val task = service.addTask("Study JUnit")

        assertTrue(service.completeTask(task.id))
        assertTrue(task.isCompleted)
    }

    @Test
    fun `deleting an unknown task returns false`() {
        val service = StudyTaskService()

        assertFalse(service.deleteTask(10))
    }

    @Test
    fun `empty task titles are rejected`() {
        val service = StudyTaskService()

        assertThrows(IllegalArgumentException::class.java) {
            service.addTask(" ")
        }
    }

    @Test
    fun `getting a task by id returns the correct task`() {
        val service = StudyTaskService()
        val task = service.addTask("Revise Maths")

        assertEquals(task, service.getTask(task.id))
    }

    @Test
    fun `getting a task with an invalid id returns null`() {
        val service = StudyTaskService()
        val task = service.addTask("Revise Maths")

        assertNull(service.getTask(10))
    }
}

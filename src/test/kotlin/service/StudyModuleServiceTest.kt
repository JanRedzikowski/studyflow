package service

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class StudyModuleServiceTest {
    private val tasks = StudyTaskService()
    private val modules = StudyModuleService(tasks)

    @Test
    fun `adding a module trims its name`() {
        val module = modules.addModule("  Networking  ")
        assertEquals("Networking", module.name)
        assertEquals(1, modules.getModules().size)
    }

    @Test
    fun `blank module names are rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            modules.addModule("  ")
        }
    }

    @Test
    fun `a module can be updated`() {
        val module = modules.addModule("Old name")
        assertTrue(modules.updateModule(module.id, "New name"))
        assertEquals("New name", modules.getModule(module.id)?.name)
    }

    @Test
    fun `updating unknown module returns false`() {
        assertFalse(modules.updateModule(99, "No module"))
        assertNull(modules.getModule(99))
    }

    @Test
    fun `one task can belong to two modules`() {
        val task = tasks.addTask("Revision")
        val first = modules.addModule("Maths")
        val second = modules.addModule("Networking")

        assertNotNull(modules.addLink(task.id, first.id))
        assertNotNull(modules.addLink(task.id, second.id))
        assertEquals(2, modules.getLinks().size)
    }

    @Test
    fun `a module can contain two tasks`() {
        val first = tasks.addTask("Revision")
        val second = tasks.addTask("Assignment")
        val module = modules.addModule("Kotlin")

        assertNotNull(modules.addLink(first.id, module.id))
        assertNotNull(modules.addLink(second.id, module.id))
        assertEquals(2, modules.getLinks().size)
    }

    @Test
    fun `a duplicate link is rejected`() {
        val task = tasks.addTask("Revision")
        val module = modules.addModule("Kotlin")

        assertNotNull(modules.addLink(task.id, module.id))
        assertNull(modules.addLink(task.id, module.id))
        assertEquals(1, modules.getLinks().size)
    }

    @Test
    fun `invalid task or module IDs cannot be linked`() {
        val task = tasks.addTask("Revision")
        val module = modules.addModule("Kotlin")

        assertNull(modules.addLink(999, module.id))
        assertNull(modules.addLink(task.id, 999))
        assertTrue(modules.getLinks().isEmpty())
    }

    @Test
    fun `updating a link changes its relationship`() {
        val task = tasks.addTask("Revision")
        val first = modules.addModule("Kotlin")
        val second = modules.addModule("Maths")
        val link = modules.addLink(task.id, first.id)!!

        assertTrue(modules.updateLink(link.id, task.id, second.id))
        assertEquals(second.id, modules.getLinks().single().moduleId)
    }

    @Test
    fun `updating a link to a duplicate is rejected`() {
        val task = tasks.addTask("Revision")
        val first = modules.addModule("Kotlin")
        val second = modules.addModule("Maths")
        val link = modules.addLink(task.id, first.id)!!
        modules.addLink(task.id, second.id)

        assertFalse(modules.updateLink(link.id, task.id, second.id))
        assertEquals(first.id, link.moduleId)
    }

    @Test
    fun `updating an unknown link returns false`() {
        assertFalse(modules.updateLink(999, 0, 0))
    }

    @Test
    fun `deleting a link keeps task and module`() {
        val task = tasks.addTask("Revision")
        val module = modules.addModule("Kotlin")
        val link = modules.addLink(task.id, module.id)!!

        assertTrue(modules.deleteLink(link.id))
        assertTrue(modules.getLinks().isEmpty())
        assertNotNull(tasks.getTask(task.id))
        assertNotNull(modules.getModule(module.id))
    }

    @Test
    fun `deleting module clears its links`() {
        val task = tasks.addTask("Revision")
        val module = modules.addModule("Kotlin")
        modules.addLink(task.id, module.id)

        assertTrue(modules.deleteModule(module.id))
        assertTrue(modules.getLinks().isEmpty())
        assertNotNull(tasks.getTask(task.id))
    }

    @Test
    fun `deleting task links does not remove its module`() {
        val task = tasks.addTask("Revision")
        val module = modules.addModule("Kotlin")
        modules.addLink(task.id, module.id)

        modules.removeLinksForTask(task.id)
        assertTrue(modules.getLinks().isEmpty())
        assertEquals(1, modules.getModules().size)
    }

    @Test
    fun `module report shows assigned task counts`() {
        val task = tasks.addTask("Revision")
        val module = modules.addModule("Kotlin")
        modules.addLink(task.id, module.id)

        assertTrue(modules.moduleReport().contains("Kotlin: 1 assigned task(s)"))
    }
}

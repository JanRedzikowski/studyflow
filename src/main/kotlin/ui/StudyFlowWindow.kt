package ui

import java.awt.BorderLayout
import java.awt.Color
import java.awt.Component
import java.awt.Dimension
import java.awt.Font
import java.awt.GridLayout
import javax.swing.*
import service.StudyTaskService
import service.StudyModuleService
import java.awt.CardLayout

class StudyFlowWindow : JFrame("StudyFlow") {

    //Apps color scheme
    private val darkPurple = Color(48, 20, 83)
    private val buttonPurple = Color(96, 55, 153)
    private val white = Color(255, 255, 255)
    private val subTitlePurple = Color(116, 104, 135)
    private val cardWhite = Color(247, 243, 252)
    private val upcomingPurple = Color(116, 104, 135)

    //TaskService
    private val taskService = StudyTaskService()
    private val moduleService = StudyModuleService(taskService)
    private var onDataChanged: () -> Unit = {}
    private var refreshModuleLists: () -> Unit = {}

    private val pageTitle = JLabel(
        "Welcome to StudyFlow!",
        SwingConstants.CENTER
    )

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(950, 600)
        setLocationRelativeTo(null)
        layout = BorderLayout()

        //Button/Navigation actions
        val dashboardButton = JButton("Dashboard")
        val tasksButton = JButton("Tasks")
        val modulesButton = JButton("Modules")

        //Create the sidebar
        val sidebar = createSidebar(
            listOf(dashboardButton, tasksButton, modulesButton))

        //Main content area
        val contentPanel = JPanel(BorderLayout())
        contentPanel.background = white
        contentPanel.border = BorderFactory.createEmptyBorder(35, 40, 35, 40)

        //Welcome heading
        pageTitle.font = Font("SansSerif", Font.BOLD, 28)
        pageTitle.foreground = darkPurple
        pageTitle.horizontalAlignment = SwingConstants.LEFT

        contentPanel.add(pageTitle, BorderLayout.NORTH)

        //Dashboard container
        val dashboardPanel = JPanel()
        dashboardPanel.layout = BoxLayout(
            dashboardPanel,
            BoxLayout.Y_AXIS
        )
        dashboardPanel.background = white

        //Dashboard subtitle
        val subtitle = JLabel("Here is your study overview.")
        subtitle.font = Font("SansSerif", Font.PLAIN, 15)
        subtitle.foreground = subTitlePurple
        subtitle.alignmentX = Component.LEFT_ALIGNMENT

        dashboardPanel.add(Box.createVerticalStrut(20))
        dashboardPanel.add(subtitle)
        dashboardPanel.add(Box.createVerticalStrut(25))


        //Statistics cards
        val statsPanel = JPanel(GridLayout(1, 3, 15, 0))
        statsPanel.background = white
        statsPanel.maximumSize = Dimension(Int.MAX_VALUE, 120)
        statsPanel.alignmentX = Component.LEFT_ALIGNMENT

        val totalCard = createStatCard("Total Tasks", "0")
        val completedCard = createStatCard("Completed", "0")
        val pendingCard = createStatCard("Pending", "0")
        statsPanel.add(totalCard)
        statsPanel.add(completedCard)
        statsPanel.add(pendingCard)

        dashboardPanel.add(statsPanel)
        dashboardPanel.add(Box.createVerticalStrut(25))



        //Upcoming tasks section
        val upcomingPanel = JPanel(BorderLayout(0, 12))
        upcomingPanel.background = cardWhite
        upcomingPanel.border = BorderFactory.createEmptyBorder(20, 20, 20, 20)
        upcomingPanel.maximumSize = Dimension(Int.MAX_VALUE, 100)
        upcomingPanel.alignmentX = Component.LEFT_ALIGNMENT
        upcomingPanel.putClientProperty("FlatLaf.style", "arc: 30")

        val upcomingTitle = JLabel("Upcoming Tasks")
        upcomingTitle.font = Font("SansSerif", Font.BOLD, 18)
        upcomingTitle.foreground = darkPurple

        val upcomingMessage = JLabel("No tasks yet. Your upcoming study tasks will appear here.")
        upcomingMessage.foreground = upcomingPurple

        //Add title and message to upcoming tasks
        upcomingPanel.add(upcomingTitle, BorderLayout.NORTH)
        upcomingPanel.add(upcomingMessage, BorderLayout.CENTER)

        //Add upcoming tasks to dashboard
        dashboardPanel.add(upcomingPanel)

        //Create pages
        val tasksPanel = createTasksPanel()

        val modulesPanel = createModulesPanel()

        // Update the dashboard and module assignments whenever tasks change.
        onDataChanged = {
            val tasks = taskService.getTasks()
            val completed = tasks.count { it.isCompleted }
            (totalCard.getComponent(1) as JLabel).text = tasks.size.toString()
            (completedCard.getComponent(1) as JLabel).text = completed.toString()
            (pendingCard.getComponent(1) as JLabel).text = (tasks.size - completed).toString()

            val pendingTasks = tasks.filter { !it.isCompleted }
            upcomingMessage.text = if (pendingTasks.isEmpty()) {
                "No pending tasks. You are all caught up!"
            } else {
                "Next task: ${pendingTasks.first().title}"
            }
            refreshModuleLists()
        }
        onDataChanged()

        //Store pages in a CardLayout
        val pages = JPanel(CardLayout())

        pages.add(dashboardPanel, "Dashboard")
        pages.add(tasksPanel, "Tasks")
        pages.add(modulesPanel, "Modules")

        contentPanel.add(pages, BorderLayout.CENTER)

        val pageLayout = pages.layout as CardLayout

        // Navigation functionality
        dashboardButton.addActionListener {
            pageTitle.text = "Welcome to StudyFlow!"
            pageLayout.show(pages, "Dashboard")
        }

        tasksButton.addActionListener {
            pageTitle.text = "My Study Tasks"
            pageLayout.show(pages, "Tasks")
        }

        modulesButton.addActionListener {
            pageTitle.text = "My Study Modules"
            pageLayout.show(pages, "Modules")
        }

        //Add main panels to the window
        add(sidebar, BorderLayout.WEST)
        add(contentPanel, BorderLayout.CENTER)
    }

    private fun createStatCard(name: String, value: String): JPanel {

        val card = JPanel(BorderLayout())
        card.background = white
        card.border = BorderFactory.createEmptyBorder(20, 20, 20, 20)

        val cardTitle = JLabel(name)
        cardTitle.foreground = darkPurple
        cardTitle.font = Font("SansSerif", Font.PLAIN, 15)

        val cardValue = JLabel(value)
        cardValue.foreground = buttonPurple
        cardValue.font = Font("SansSerif", Font.BOLD, 32)

        card.add(cardTitle, BorderLayout.NORTH)
        card.add(cardValue, BorderLayout.CENTER)

        return card
    }

    private fun createSidebar(buttons: List<JButton>): JPanel {

        // Create sidebar
        val sidebar = JPanel()
        sidebar.layout = BoxLayout(sidebar, BoxLayout.Y_AXIS)
        sidebar.preferredSize = Dimension(220,0)
        sidebar.background = darkPurple
        sidebar.border = BorderFactory.createEmptyBorder(20, 20, 20, 20)

        //Sidebar title
        val title = JLabel("StudyFlow")
        title.font = Font("SansSerif", Font.BOLD, 26)
        title.foreground = white
        title.alignmentX = Component.LEFT_ALIGNMENT

        sidebar.add(title)
        sidebar.add(Box.createVerticalStrut(30))

        //Navigation buttons
        for(button in buttons){
            button.background = buttonPurple
            button.foreground = white
            button.maximumSize = Dimension(Int.MAX_VALUE, 45)
            button.alignmentX = Component.LEFT_ALIGNMENT

            button.putClientProperty(
                "JButton.buttonType",
                "roundRect"
            )

            sidebar.add(button)
            sidebar.add(Box.createVerticalStrut(10))
        }

        return sidebar


    }

    private fun createDashboard(): JPanel {
        val dashboardPanel = JPanel()

        dashboardPanel.layout = BoxLayout(
            dashboardPanel,
            BoxLayout.Y_AXIS
        )

        dashboardPanel.background = white

        return dashboardPanel
    }

    private fun createTasksPanel(): JPanel {
        val tasksPanel = JPanel(BorderLayout(0, 15))
        tasksPanel.background = white

        val listModel = DefaultListModel<String>()
        val taskList = JList(listModel)
        taskList.font = Font("SansSerif", Font.PLAIN, 16)
        taskList.background = cardWhite
        taskList.foreground = darkPurple

        // Track the task IDs currently displayed, even when filtered.
        val visibleTaskIds = ArrayList<Int>()
        val searchField = JTextField(15)
        searchField.toolTipText = "Search task titles"
        val statusFilter = JComboBox(arrayOf("All", "Pending", "Completed"))

        fun refreshTasks() {
            listModel.clear()
            visibleTaskIds.clear()
            val search = searchField.text.trim()

            for (task in taskService.getTasks()) {
                val matchesSearch = task.title.contains(search, ignoreCase = true)
                val matchesStatus = when (statusFilter.selectedItem) {
                    "Pending" -> !task.isCompleted
                    "Completed" -> task.isCompleted
                    else -> true
                }
                if (matchesSearch && matchesStatus) {
                    val status = if (task.isCompleted) "Completed" else "Pending"
                    visibleTaskIds.add(task.id)
                    listModel.addElement("${task.id}: ${task.title} - $status")
                }
            }
            onDataChanged()
        }

        fun selectedTaskId(): Int? {
            val index = taskList.selectedIndex
            if (index == -1) {
                JOptionPane.showMessageDialog(this, "Please select a task.")
                return null
            }
            return visibleTaskIds[index]
        }

        val addButton = JButton("Add")
        val editButton = JButton("Edit")
        val completeButton = JButton("Complete")
        val deleteButton = JButton("Delete")

        val buttonPanel = JPanel(GridLayout(1, 4, 10, 0))
        buttonPanel.background = white
        for (button in listOf(addButton, editButton, completeButton, deleteButton)) {
            button.background = buttonPurple
            button.foreground = white
            buttonPanel.add(button)
        }

        addButton.addActionListener {
            val title = JOptionPane.showInputDialog(this, "Enter task title:")
            if (title != null) {
                if (title.isBlank()) {
                    JOptionPane.showMessageDialog(this, "Task title cannot be empty.")
                } else {
                    taskService.addTask(title)
                    refreshTasks()
                }
            }
        }

        editButton.addActionListener {
            val id = selectedTaskId() ?: return@addActionListener
            val task = taskService.getTask(id) ?: return@addActionListener
            val title = JOptionPane.showInputDialog(this, "Edit task title:", task.title)
            if (title != null) {
                if (title.isBlank()) {
                    JOptionPane.showMessageDialog(this, "Task title cannot be empty.")
                } else {
                    taskService.updateTask(id, title)
                    refreshTasks()
                }
            }
        }

        completeButton.addActionListener {
            val id = selectedTaskId() ?: return@addActionListener
            taskService.completeTask(id)
            refreshTasks()
        }

        deleteButton.addActionListener {
            val id = selectedTaskId() ?: return@addActionListener
            if (taskService.deleteTask(id)) {
                moduleService.removeLinksForTask(id)
                refreshTasks()
            }
        }

        val filterButton = JButton("Filter")
        val clearButton = JButton("Clear")
        for (button in listOf(filterButton, clearButton)) {
            button.background = buttonPurple
            button.foreground = white
        }
        filterButton.addActionListener { refreshTasks() }
        clearButton.addActionListener {
            searchField.text = ""
            statusFilter.selectedItem = "All"
            refreshTasks()
        }

        val filterPanel = JPanel(BorderLayout(8, 0))
        filterPanel.background = white
        filterPanel.add(searchField, BorderLayout.CENTER)
        val filterOptions = JPanel(GridLayout(1, 3, 8, 0))
        filterOptions.background = white
        filterOptions.add(statusFilter)
        filterOptions.add(filterButton)
        filterOptions.add(clearButton)
        filterPanel.add(filterOptions, BorderLayout.EAST)

        val topPanel = JPanel(BorderLayout(0, 10))
        topPanel.background = white
        topPanel.add(buttonPanel, BorderLayout.NORTH)
        topPanel.add(filterPanel, BorderLayout.SOUTH)

        tasksPanel.add(topPanel, BorderLayout.NORTH)
        tasksPanel.add(JScrollPane(taskList), BorderLayout.CENTER)
        refreshTasks()
        return tasksPanel
    }

    private fun createModulesPanel(): JPanel {
        val modulesPanel = JPanel(BorderLayout(0, 12))
        modulesPanel.background = white

        val moduleModel = DefaultListModel<String>()
        val moduleList = JList(moduleModel)
        moduleList.font = Font("SansSerif", Font.PLAIN, 15)
        moduleList.background = cardWhite
        moduleList.foreground = darkPurple

        val linkModel = DefaultListModel<String>()
        val linkList = JList(linkModel)
        linkList.font = Font("SansSerif", Font.PLAIN, 15)
        linkList.background = cardWhite
        linkList.foreground = darkPurple

        // Refresh both lists after adding, editing or deleting modules and links.
        refreshModuleLists = {
            moduleModel.clear()
            for (module in moduleService.getModules()) {
                moduleModel.addElement("${module.id}: ${module.name}")
            }
            linkModel.clear()
            for (link in moduleService.getLinks()) {
                val taskTitle = taskService.getTask(link.taskId)?.title ?: "Unknown task"
                val moduleName = moduleService.getModule(link.moduleId)?.name ?: "Unknown module"
                linkModel.addElement("${link.id}: $taskTitle → $moduleName")
            }
        }

        val addModule = JButton("Add Module")
        val editModule = JButton("Rename Module")
        val deleteModule = JButton("Delete Module")
        val moduleButtons = JPanel(GridLayout(1, 3, 8, 0))
        moduleButtons.background = white
        for (button in listOf(addModule, editModule, deleteModule)) {
            button.background = buttonPurple
            button.foreground = white
            moduleButtons.add(button)
        }

        fun selectedModuleId(): Int? {
            val index = moduleList.selectedIndex
            if (index == -1) {
                JOptionPane.showMessageDialog(this, "Please select a module.")
                return null
            }
            return moduleService.getModules()[index].id
        }

        addModule.addActionListener {
            val name = JOptionPane.showInputDialog(this, "Enter module name:")
            if (name != null) {
                if (name.isBlank()) {
                    JOptionPane.showMessageDialog(this, "Module name cannot be empty.")
                } else {
                    moduleService.addModule(name)
                    refreshModuleLists()
                }
            }
        }

        editModule.addActionListener {
            val id = selectedModuleId() ?: return@addActionListener
            val module = moduleService.getModule(id) ?: return@addActionListener
            val name = JOptionPane.showInputDialog(this, "Rename module:", module.name)
            if (name != null) {
                if (name.isBlank()) {
                    JOptionPane.showMessageDialog(this, "Module name cannot be empty.")
                } else {
                    moduleService.updateModule(id, name)
                    refreshModuleLists()
                }
            }
        }

        deleteModule.addActionListener {
            val id = selectedModuleId() ?: return@addActionListener
            val confirmation = JOptionPane.showConfirmDialog(
                this, "Delete this module and remove its task assignments?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION
            )
            if (confirmation == JOptionPane.YES_OPTION) {
                moduleService.deleteModule(id)
                refreshModuleLists()
            }
        }

        // Two dropdowns make it easy to assign a task to any module.
        fun chooseAssignment(existingLinkId: Int? = null): Pair<Int, Int>? {
            val tasks = taskService.getTasks()
            val modules = moduleService.getModules()
            if (tasks.isEmpty() || modules.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Add at least one task and one module first.")
                return null
            }

            val taskChoice = JComboBox(tasks.map { "${it.id}: ${it.title}" }.toTypedArray())
            val moduleChoice = JComboBox(modules.map { "${it.id}: ${it.name}" }.toTypedArray())

            if (existingLinkId != null) {
                val link = moduleService.getLinks().find { it.id == existingLinkId }
                if (link != null) {
                    taskChoice.selectedIndex = tasks.indexOfFirst { it.id == link.taskId }.coerceAtLeast(0)
                    moduleChoice.selectedIndex = modules.indexOfFirst { it.id == link.moduleId }.coerceAtLeast(0)
                }
            }

            val choices = JPanel(GridLayout(2, 2, 8, 8))
            choices.add(JLabel("Task:"))
            choices.add(taskChoice)
            choices.add(JLabel("Module:"))
            choices.add(moduleChoice)

            val result = JOptionPane.showConfirmDialog(
                this, choices, "Task assignment", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            )
            if (result != JOptionPane.OK_OPTION) return null
            return Pair(tasks[taskChoice.selectedIndex].id, modules[moduleChoice.selectedIndex].id)
        }

        fun selectedLinkId(): Int? {
            val index = linkList.selectedIndex
            if (index == -1) {
                JOptionPane.showMessageDialog(this, "Please select an assignment.")
                return null
            }
            return moduleService.getLinks()[index].id
        }

        val assignButton = JButton("Assign Task")
        val changeButton = JButton("Change Link")
        val removeButton = JButton("Unassign")
        val reportButton = JButton("Report")
        val linkButtons = JPanel(GridLayout(1, 4, 8, 0))
        linkButtons.background = white
        for (button in listOf(assignButton, changeButton, removeButton, reportButton)) {
            button.background = buttonPurple
            button.foreground = white
            linkButtons.add(button)
        }

        assignButton.addActionListener {
            val assignment = chooseAssignment() ?: return@addActionListener
            if (moduleService.addLink(assignment.first, assignment.second) == null) {
                JOptionPane.showMessageDialog(this, "That assignment already exists.")
            }
            refreshModuleLists()
        }

        changeButton.addActionListener {
            val id = selectedLinkId() ?: return@addActionListener
            val assignment = chooseAssignment(id) ?: return@addActionListener
            if (!moduleService.updateLink(id, assignment.first, assignment.second)) {
                JOptionPane.showMessageDialog(this, "Cannot change to a duplicate assignment.")
            }
            refreshModuleLists()
        }

        removeButton.addActionListener {
            val id = selectedLinkId() ?: return@addActionListener
            moduleService.deleteLink(id)
            refreshModuleLists()
        }

        reportButton.addActionListener {
            JOptionPane.showMessageDialog(
                this, moduleService.moduleReport(), "Module report",
                JOptionPane.INFORMATION_MESSAGE
            )
        }

        val moduleColumn = JPanel(BorderLayout(0, 8))
        moduleColumn.background = white
        moduleColumn.add(JLabel("Modules"), BorderLayout.NORTH)
        moduleColumn.add(JScrollPane(moduleList), BorderLayout.CENTER)

        val linkColumn = JPanel(BorderLayout(0, 8))
        linkColumn.background = white
        linkColumn.add(JLabel("Task assignments"), BorderLayout.NORTH)
        linkColumn.add(JScrollPane(linkList), BorderLayout.CENTER)

        val twoLists = JPanel(GridLayout(1, 2, 12, 0))
        twoLists.background = white
        twoLists.add(moduleColumn)
        twoLists.add(linkColumn)

        modulesPanel.add(moduleButtons, BorderLayout.NORTH)
        modulesPanel.add(twoLists, BorderLayout.CENTER)
        modulesPanel.add(linkButtons, BorderLayout.SOUTH)

        refreshModuleLists()
        return modulesPanel
    }
}

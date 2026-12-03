package ui

import java.awt.BorderLayout
import java.awt.Color
import java.awt.Component
import java.awt.Dimension
import java.awt.Font
import java.awt.GridLayout
import javax.swing.*
import service.StudyTaskService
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

        statsPanel.add(createStatCard("Total Tasks", "0"))
        statsPanel.add(createStatCard("Completed", "0"))
        statsPanel.add(createStatCard("Pending", "0"))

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

        val modulesPanel = JPanel()
        modulesPanel.background = white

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
            pageTitle.text = "Modules - Coming Soon!"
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

        //Create tasks panel
        val tasksPanel = JPanel(BorderLayout(0, 15))
        tasksPanel.background = white

        //Create the task list
        val listModel = DefaultListModel<String>()
        val taskList = JList(listModel)

        taskList.font = Font("SansSerif", Font.PLAIN, 16)
        taskList.background = cardWhite
        taskList.foreground = darkPurple

        //Refresh hthe list after changes
        fun refreshTasks(){
            listModel.clear()

            for (task in taskService.getTasks()) {
                val status = if (task.isCompleted) "Completed" else "Pending"

                listModel.addElement(
                    "${task.id}: ${task.title} - $status"
                )
            }
        }

        //Create buttons
        val addButton = JButton("Add")
        val editButton = JButton("Edit")
        val completeButton = JButton("Complete")
        val deleteButton = JButton("Delete")

        val buttonPanel = JPanel(GridLayout(1, 4, 10, 0))
        buttonPanel.background = white

        for (button in listOf(addButton, editButton, completeButton, deleteButton)){
            button.background = buttonPurple
            button.foreground = white
            buttonPanel.add(button)
        }

        //Add task
        addButton.addActionListener {
            val title = JOptionPane.showInputDialog(
                this, "Enter task title:"
            )

            if (title != null) {
                if(title.isBlank()) {
                    JOptionPane.showMessageDialog(
                        this, "Task title cannot be empty."
                    )
                } else {
                    taskService.addTask(title)
                    refreshTasks()
                }
            }
        }

        //Edit task
        editButton.addActionListener {
            val index = taskList.selectedIndex

            if (index == -1) {
                JOptionPane.showMessageDialog(
                    this, "Please select a task."
                )
            } else {
                val task = taskService.getTasks()[index]

                val newTitle = JOptionPane.showInputDialog(
                    this, "Edit task title:", task.title
                )

                if (newTitle != null) {
                    if (newTitle.isBlank()) {
                        JOptionPane.showMessageDialog(
                            this, "Task title cannot be empty."
                        )
                    } else {
                        taskService.updateTask(task.id, newTitle)
                        refreshTasks()
                    }
                }
            }
        }

        //Complete task
        completeButton.addActionListener {
            val index = taskList.selectedIndex

            if (index == -1) {
                JOptionPane.showMessageDialog(
                    this, "Please select a task."
                )
                }else {
                val task = taskService.getTasks()[index]
                taskService.completeTask(task.id)
                refreshTasks()
            }
        }

        //Delete task
        deleteButton.addActionListener {
            val index = taskList.selectedIndex

            if (index == -1) {
                JOptionPane.showMessageDialog(
                    this, "Please select a task."
                )
            }else {
                val task = taskService.getTasks()[index]
                taskService.deleteTask(task.id)
                refreshTasks()
            }
        }

        //Display components
        tasksPanel.add(buttonPanel, BorderLayout.NORTH)
        tasksPanel.add(JScrollPane(taskList), BorderLayout.CENTER)

        refreshTasks()
        return tasksPanel
    }

}
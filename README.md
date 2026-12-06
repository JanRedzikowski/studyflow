# StudyFlow

**StudyFlow** is a Kotlin desktop application for organising college study tasks and modules. Developed as a second-year Software Systems Development project at South East Technological University (SETU).

## Features

- **Task management:** create, view, edit, complete, and delete study tasks.
- **Search and filter:** search tasks by title and filter by pending/completed status.
- **Module management:** create, view, rename, and delete college modules.
- **Many-to-many relationship:** one task may be assigned to multiple modules, and each module may contain multiple tasks.
- **Link CRUD:** assign a task to a module, view assignments, change the task or module, and unassign without deleting either record.
- **Dashboard:** live counts of total, completed and pending tasks; next pending task.
- **Reports:** number of assigned tasks per module.
- **Validation:** blank task/module names, missing selections, invalid IDs and duplicate links are handled.
- **Automated testing:** JUnit 5 tests run through Gradle and GitHub Actions.

## Technology

- Kotlin (JVM), Java Swing and FlatLaf for the interface
- Gradle for builds and tasks
- JUnit 5 for unit tests
- GitHub Actions for continuous integration

## Requirements

- **Java 25 JDK**, or a Gradle environment able to provide the Java 25 toolchain.
- Internet connection on first build for Gradle and library dependencies.

## Run locally

On **Windows**, open PowerShell in the project folder:

```powershell
.\gradlew.bat clean build --console=plain
.\gradlew.bat run
```

On **macOS/Linux**:

```bash
./gradlew clean build --console=plain
./gradlew run
```

To run the tests alone:

```powershell
.\gradlew.bat test --console=plain
```

Extra Gradle tasks: `projectInfo` prints project information; `verifyStudyFlow` runs the full build and tests.

## How to use

1. Open **Tasks** and add a task. Select it to Edit, Complete or Delete.
2. Use the search field and status dropdown on Tasks to filter the list; click **Filter**. **Clear** resets the filter.
3. Open **Modules** and add a module. Select a module to rename or delete it.
4. Click **Assign Task**, choose a task and module from the dropdowns, and confirm.
5. The right-hand list displays the links. Select one to **Change Link** or **Unassign**.
6. Click **Report** for the number of tasks assigned to each module.
7. Open **Dashboard** to see task counts and the next pending task.

## Data model

- `StudyTask`: task ID, title and completed status
- `StudyModule`: module ID and name
- `TaskModuleLink`: relationship ID, task ID and module ID

The separate link entity implements the many-to-many relationship, including create/read/update/delete operations.

## Known limitations

- **Data is stored in memory only.** Tasks, modules and assignments are reset when the application closes.
- There are no due dates or account/login features; the next pending task is shown in creation order.
- This is a coursework desktop application, not a packaged Windows installer.

## Development

The project uses feature branches, GitHub Issues, Pull Requests, CI and tagged releases to track development. Each feature can be built and tested independently.

Developed for SETU's second-year Software Systems Development coursework.

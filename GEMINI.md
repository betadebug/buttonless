# LightenLift Android Project Guidelines

---

## 🏛️ Architectural & Coding Mandates

Whenever writing code to solve a problem, create a feature, fix a bug, or perform any refactoring in this Android project, you **MUST** follow:

1. **SOLID Principles**
2. **MVVM (Model-View-ViewModel) Pattern Architecture**

---

### 1. SOLID Principles

Ensure all classes, interfaces, and functions adhere to the five SOLID design principles:

- **S - Single Responsibility Principle (SRP)**:
  - Each class, function, or module must have one and only one reason to change.
  - Activities and Fragments must only handle UI rendering and user interactions.
  - ViewModels must only manage UI state and handle presentation logic.
  - Repositories must handle data operations and coordination between data sources.
  - Do not mix business logic, network/database calls, and UI logic in a single class.

- **O - Open/Closed Principle (OCP)**:
  - Software entities should be open for extension but closed for modification.
  - Design components using abstractions (interfaces or abstract classes) so new behaviors can be added without rewriting existing, tested code.

- **L - Liskov Substitution Principle (LSP)**:
  - Subtypes must be substitutable for their base types without altering application correctness.
  - Avoid overriding base methods with empty or unsupported operation exceptions.

- **I - Interface Segregation Principle (ISP)**:
  - Clients should not be forced to depend on interfaces they do not use.
  - Prefer small, cohesive, and role-specific interfaces over monolithic interfaces.

- **D - Dependency Inversion Principle (DIP)**:
  - High-level modules must not depend on low-level modules; both should depend on abstractions.
  - Abstractions should not depend upon details; details should depend upon abstractions.
  - ViewModels and business logic must depend on repository interfaces/abstractions rather than concrete data source implementations.

---

### 2. MVVM (Model-View-ViewModel) Architecture

All Android components in the project must strictly adhere to the MVVM layer separation:

#### A. View Layer (`Activity`, `Fragment`, Custom Views, Dialogs)

- **Responsibilities**:
  - Inflate and render UI components using **ViewBinding**.
  - Observe observables (`LiveData`, `StateFlow`, `SharedFlow`) exposed by the ViewModel and update the UI accordingly.
  - Capture user interactions (clicks, input, gestures) and delegate them to the ViewModel.
- **Strict Prohibitions**:
  - **NO direct database, Firebase, or network operations** inside Views.
  - **NO business logic** or data transformations inside Views.
  - Views should remain as "dumb" and declarative as possible.

#### B. ViewModel Layer (`androidx.lifecycle.ViewModel`)

- **Responsibilities**:
  - Manage and expose UI state (`UiState`, `Resource`, `LiveData`, `StateFlow`).
  - Process UI events and execute business/presentation logic.
  - Communicate with the Model/Repository layer to fetch and persist data.
  - Handle asynchronous work safely using `viewModelScope` and Kotlin Coroutines.
- **Strict Prohibitions**:
  - **NEVER hold references to `Context`, `Activity`, `Fragment`, or `View`** in a ViewModel (prevents memory leaks). If context is needed, use `AndroidViewModel` with `applicationContext` only when strictly necessary, or inject appropriate abstractions.

#### C. Model / Repository Layer (Data & Domain)

- **Responsibilities**:
  - **Repository**: Single source of truth for application data. Manages data from local storage (DataStore, SharedPreferences, Room/Cache) and remote services (Firebase Firestore, Realtime Database, APIs).
  - **Data Models / Entities**: Pure data classes representing domain objects and UI models.
  - Exposes clean coroutine suspend functions or reactive Flows to the ViewModel.

---

### 3. General Kotlin & Android Best Practices

- **Idiomatic Kotlin**:
  - Leverage Kotlin Coroutines and Flows for asynchronous operations.
  - Use sealed classes/interfaces for representing UI state (e.g., `Loading`, `Success`, `Error`).
- **ViewBinding**:
  - Use ViewBinding for type-safe and null-safe view access. Clean up binding references in Fragment `onDestroyView()`.
- **Resource Management**:
  - Do not hardcode strings, dimensions, or colors; define them in Android XML resource files (`res/values/strings.xml`, etc.).
- **Documentation & Code Integrity**:
  - Maintain documentation integrity: preserve all existing comments, docstrings, and copyright headers.

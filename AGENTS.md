# Agent Guidelines & Instructions

All agents and assistants working on this repository must strictly adhere to the following instructions:

1. **Read `GEMINI.md` First**:
   - Whenever you run, write code, or make a plan, first of all you need to read the [`GEMINI.md`](file:///C:/Users/RAJU/AndroidStudioProjects/Buttonless/GEMINI.md) file and follow all protocols and project guidelines defined within it.

2. **Use Graphify for Search & Exploration**:
   - When you need to search anything or explore the codebase architecture, dependencies, and call flows, you can use `graphify` (e.g., query the knowledge graph in `graphify-out/` or run `graphify query "<question>"`).

3. **Maintain SOLID Principles**:
   - When writing code, you must maintain and strictly adhere to the five SOLID principles (Single Responsibility, Open/Closed, Liskov Substitution, Interface Segregation, and Dependency Inversion).

4. **Follow MVVM Architecture Pattern**:
   - The application must strictly follow the MVVM (Model-View-ViewModel) architectural pattern:
     - **View**: Handles UI rendering and user interactions only (using ViewBinding). No business logic or direct data queries.
     - **ViewModel**: Manages and exposes UI state (`StateFlow`, `LiveData`), processes UI events, and coordinates with repositories. Never hold View or Context references.
     - **Model / Repository**: Serves as the single source of truth for application data.

5. **Kotlin & Modern Android Practices**:
   - We are using Kotlin to develop the application. Leverage idiomatic Kotlin and Android features, including:
     - Kotlin Coroutines & Flow for asynchronous operations
     - ViewBinding for type-safe and null-safe view access
     - Lazy loading (`by lazy`, delegate properties)
     - Sealed classes/interfaces for UI states

# Voyra — Product Architecture

## Layered Architecture Overview

Voyra adopts a three-layer architecture: presentation, business logic, and data layers. This layered decoupling isolates user interface interactions, Turn scene exploration, AI-assisted recommendations, and underlying data resources, enabling independent module iteration for the V1 MVP and future expansion.

### Presentation Layer
#### Views & Pages

This section covers all user-facing views, including global navigation, the Turn scene explorer, product listings, product detail pages, the AI Assistant interface, and the demo login page.

#### Interactive Controls & UI Feedback
- **User interaction points**
  - Turn scene toggle actions.
  - Keyword search submission.
  - Page navigation & browsing clicks.
  - Demo login submission.
  - AI recommendation item clicks.
- **Basic UI feedback states**
  - Loading states.
  - Empty states.
  - Simple feedback messages.

#### Responsibility Boundary
- **In-Scope**
  - Capture user interactions.
  - Dispatch events upward.
  - Render views and async results.
  - Present basic UI feedback states.
- **Out-Of-Scope**
  - Evaluate business rules and action eligibility.
  - Transform raw data, process payloads, or persist records.
  - Run authentication and authorization verification.
  - Implement advanced interaction logic and sophisticated feedback.

### Business Logic Layer

The Business Logic Layer serves as an intermediary between the presentation layer and the data layer. It receives commands from the presentation layer, evaluates business rules, orchestrates core business workflows, interfaces with the data layer, and packages results for return to the presentation layer.

- **In-Scope**
  - Validate incoming requests and enforce business-level constraints.
  - Orchestrate multi-step workflows and coordinate execution logic.
  - Transform and aggregate data into structured response models for the presentation layer.
  - Execute core domain calculations, including pricing logic and state transitions.
- **Out-Of-Scope**
  - Render views, UI layouts or interactive feedback mechanisms.
  - Write raw SQL and implement low-level persistence details.
  - Handle HTTP routing, infrastructure configuration and low-level serialization details.

### Data Layer

The data layer is the lowest-level persistence abstraction within the system. It exposes standardized data access interfaces, encapsulates storage internals, and abstracts away underlying implementation differences. It is invoked exclusively by the business logic layer and holds no business rules.

- **In-Scope**
  - Execute CRUD operations and construct queries against the underlying storage.
  - Map database records to domain entities and vice versa.
  - Execute persistence transactions within boundaries defined by the business logic layer.
  - Enforce data constraints and preserve data integrity.
- **Out-Of-Scope**
  - Evaluate business rules and perform semantic validation.
  - Define transaction boundaries and orchestrate cross-service workflows.
  - Assemble response models for the presentation layer.
  
### Core Module Breakdown

This section partitions Voyra into five core functional modules. Each module owns distinct responsibilities and collaborates to deliver a cohesive outfit recommendation and shopping experience.

#### Navigation Module

**Role:** Provides global navigation, category browsing, search entry, and demo access control.

**Responsibilities:**
- Deliver global navigation and category browsing to enable navigation between core views.
- Provide search entry points for user discovery.
- Expose demo login entry points and initiate demo access-control workflows.

**Dependencies:**
- Presentation Layer.
- Business Logic Layer.

#### Turn Interaction Module

**Role**: Drives the Turn-based interaction experience and enables scene-focused outfit discovery.

**Responsibilities**:
- Respond to user clicks on the Turn button and trigger scene transitions.
- Dispatch exploration requests to the business logic layer for execution.
- Render updated exploration views following scene transitions.

**Dependencies**:
- Presentation Layer
- Business Logic Layer
- Data Layer

#### Style Lookbook Module

**Role**: Delivers fashion outfit recommendations and supports basic AI conversational interactions within style views.

**Responsibilities**:
- Render preview collections of fashion outfit recommendations.
- Embed the AI conversation entry point within recommended content layouts.
- Dispatch conversation requests to the business logic layer for processing.
- Display conversational responses within the current style content context.

**Dependencies**:
- Presentation Layer
- Business Logic Layer

#### Product Detail Module

**Role**: Presents complete product details and assists users in making purchase decisions within product views.

**Responsibilities**:
- Render product details, including images, descriptions, prices, attributes, and available variants.
- Provide interactive selection for options such as size and color.
- Trigger add-to-cart and purchase requests and dispatch them to the business logic layer for processing.

**Dependencies**:
- Presentation Layer
- Business Logic Laye
- Data Layer
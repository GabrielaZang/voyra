# MVP Feature List

## Module Overview

This document defines the MVP functional scope for Voyra. Modules follow principles of single responsibility, loose coupling and iterative evolution, and are decoupled by business boundaries while aligning with the core exploration logic powered by Turn. Capabilities are categorized into V1.0 deliverables and future-iteration candidates, ensuring stable delivery for the initial release while reserving room for subsequent expansion.

## Platform Technology Baseline

- **Frontend**: React + TypeScript, frontend state management, shared component library, utility and constant sets
- **Backend**: Spring Boot 3, MyBatis, MySQL, Maven, Git, Linux

## Module Breakdown

### Primary Business Modules

- **M-001 | Turn-Centric Core Module**
  - **Responsibility**: Core product capability. Triggers scenario transitions, maintains scenario context, loads corresponding content, enables style browsing and detailed item inspection within selected scenarios, and drives styling exploration through the Turn mechanism.
  - **Tech Stack**: Frontend: React + TypeScript; frontend state management drives view updates and invokes backend APIs to fetch and render scenario, style and item data. Backend: builds on the platform baseline to expose data query services and APIs for scenarios, styles and items.
  - **Scope**: V1.0 deliverable
  - **Dependencies**: M-004

- **M-002 | AI Inspiration Interaction Module**
  - **Responsibility**: Provides an entry point for inspirational interaction. It currently leverages predefined backend keyword rules to simulate styling guidance responses with reserved interfaces; external AI APIs will be integrated in later releases to expand interaction capabilities.
  - **Tech Stack**: Frontend: React + TypeScript; handles keyword input and feedback rendering, and calls backend APIs to retrieve results. Backend: builds on the platform baseline and implements keyword-matching logic for simulated local responses; reserves interfaces for future integration with external AI APIs.
  - **Scope**: V1.0 deliverable
  - **Dependencies**: M-001, M-004

- **M-003 | Editorial Lookbook & Trend Recommendation Module**
  - **Responsibility**: Presents curated lookbook-style trend content and delivers alternative styling references.
  - **Tech Stack**: Frontend: React + TypeScript; invokes backend APIs to fetch and render trend assets. Backend: builds on the platform baseline and exposes data query APIs for editorial trend content.
  - **Scope**: V1.0 deliverable
  - **Dependencies**: M-004

### Foundation Module

- **M-004 | Global Foundation Support Module**
  - **Responsibility**: Provides foundational support across navigation, search, authentication, shared components, global configuration, utility functions and data governance for all business modules.
  - **Tech Stack**: Frontend: React + TypeScript; frontend state management, shared component library, utility and constant sets. Backend: builds on the platform baseline to deliver underlying services covering authentication, permission governance, global configuration and foundational caching to support all business modules.
  - **Scope**: V1.0 deliverable
  - **Dependencies**: None

## Module Dependency & Iteration Mapping

All primary business modules depend on the global foundation support module. The Turn-centric core establishes the primary workflow and supplies scenario context for the AI inspiration interaction module. Future iterations will continuously extend capabilities and gradually activate reserved interfaces to integrate external AI APIs. MyBatis-Plus may be introduced as an enhancement during implementation to streamline single-table CRUD and pagination development, while remaining rooted in MyBatis without breaking the existing core architecture.
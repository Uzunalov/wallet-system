# CQRS & Event Sourcing Wallet System

This project demonstrates a high-quality implementation of CQRS (Command Query Responsibility Segregation) and Event Sourcing in a Fintech-style Wallet/Ledger system using Java 17, Spring Boot 3, and a multi-module Gradle structure.

## 🏗 Architecture Overview

The system is divided into separate modules to enforce clear architectural boundaries and prepare for future microservices split.

- **wallet-common**: Shared value objects (Money, WalletId), base classes for Commands/Events, and domain exceptions.
- **wallet-command**: The write side. Contains the `WalletAggregate` (Event Sourced), command handlers, and a JPA-based `EventStore` with PostgreSQL.
- **wallet-query**: The read side. Contains JPA projections (`WalletBalanceView`, `TransactionHistoryView`) and optimized read repositories.
- **wallet-app**: The entry point. Spring Boot configuration, REST controllers, and Flyway migrations.

## 🧩 Why CQRS?

**CQRS** is used to separate the models for updating information from the models for reading information. 
- **Scalability**: Read and write workloads often have different performance characteristics. CQRS allows scaling them independently.
- **Complexity Management**: By separating business logic (commands) from data presentation (queries), each side remains simpler and more focused.
- **Optimized Data Schemas**: The read side can use a schema that is highly optimized for queries (e.g., flat tables, search indexes), while the write side focuses on domain integrity.

## 📜 Why Event Sourcing?

**Event Sourcing** ensures that every change to the state of an application is captured in an event object, and these event objects are themselves stored in the sequence they were applied.
- **Audit Trail**: You get a 100% accurate history of how the current state was reached. In fintech, this is crucial for compliance and auditing.
- **Temporal Query**: You can reconstruct the state of the system at any point in time.
- **Root Cause Analysis**: If a bug is found, you can replay the events to see exactly what happened.
- **No Data Loss**: Unlike CRUD, which overwrites data, Event Sourcing only appends.

## 🔄 Command vs Query Responsibilities

- **Commands**: Capture the intent of the user. They are validated against the current state (reconstructed from events) and result in new events being produced. Commands *change* state but do not return data (except perhaps an ID).
- **Queries**: Retrieve data for display. They never modify state. They use pre-computed "projections" updated by event listeners.

## ⚖️ Eventual Consistency Trade-offs

In this architecture, the read model is updated asynchronously (or via synchronous event listeners in this monolith). This leads to **Eventual Consistency**:
- **Benefit**: The write side is not slowed down by complex read-model updates or cross-database transactions.
- **Trade-off**: A user might not see their update immediately after performing a command. The UI must handle this (e.g., optimistic updates or polling).

## 🚀 Snapshots

This version implements **Snapshot persistence** to optimize aggregate rebuilds:
- **Problem**: Replaying thousands of events to rebuild an aggregate's state can become slow.
- **Solution**: The `JpaEventStore` supports saving and loading snapshots. To rebuild the state, the system loads the latest snapshot and only replays events that occurred after it.
- **Trigger**: Snapshots can be saved periodically or on-demand to ensure high performance.

## 📊 Structured Logging & Observability

Observability is a first-class citizen in this system:
- **Correlation ID**: Every request is assigned a `correlationId` (MDC) which is propagated from the REST controller to the command, event, and eventually the database.
- **SLF4J + MDC**: Logs include the `correlationId`, allowing you to trace a single request across the entire system.
- **Domain Logging**: Key lifecycle events (command received, event persisted, projection updated) are logged with meaningful context.

## 🗄 Persistence Strategy

- **EventStore**: An append-only table `events` stores all domain events as JSON.
- **Snapshots**: A `snapshots` table stores the serialized state of aggregates.
- **Projections**: The read side uses separate tables (`wallet_balance_view`, `transaction_history_view`) optimized for queries.
- **Flyway**: Database schema is versioned and managed automatically.

## 🚫 Common Anti-patterns to Avoid

- **Anemic Domain Model**: Putting business logic in services instead of the Aggregate.
- **Reusing Domain Entities for Queries**: This couples the two sides and defeats the purpose of CQRS.
- **Commands returning Data**: Violates the principle that commands should only return success/failure or an ID.
- **Putting Logic in Event Listeners**: Listeners should only update the read model, not enforce business rules.
- **Sharing Database Tables**: Command and Query sides should ideally have their own storage to remain truly decoupled.

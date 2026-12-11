<!-- sdlc:auto:start adr -->
# ADR-0004: Use AWS for Cloud

Status: Accepted  
Date: 2026-12-11

## Context and Problem Statement

Which Cloud technology does the project use? Decided in architecture v1.

## Considered Options

- AWS
- Azure
- GCP

## Decision Outcome

Chosen option: AWS, because Approved stack. S3 + CloudFront serve the SPA, App Runner runs the containerized Spring Boot API without server management, and RDS for PostgreSQL 16 provides a managed database with automated backups and encryption at rest.

## Consequences

App Runner gives less low-level control than ECS/EC2, but removes server management which suits a lightweight personal deployment.
<!-- sdlc:auto:end adr -->
# Deployment Guide

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start how-it-deploys -->
Pushes to `main` run `.github/workflows/deploy.yml`, which builds the API image (if there is a backend) and deploys the SPA to AWS Amplify. Commits touching only `docs/sdlc/**` don't deploy. Deployments can also be started from the platform's Deployment tab.
<!-- sdlc:auto:end how-it-deploys -->

<!-- sdlc:auto:start environments -->
| Name | Service | Runtime | Scaling | Environment |
|---|---|---|---|---|
| Web SPA Hosting | AWS S3 + CloudFront | Static Angular 22 build | CDN edge, serverless | dev |
| API Service | AWS App Runner | Spring Boot 4.1 on JVM (container) | 1 instance, auto-scale on request volume | dev |
| Database | AWS RDS for PostgreSQL 16 | PostgreSQL 16 managed | Single instance with automated daily backups | dev |
<!-- sdlc:auto:end environments -->

<!-- sdlc:auto:start live -->
**Frontend URL:** https://pc8430fae8d52.dshared.amplifyapp.local

**Backend URL:** https://c8430fae8d52.local.awsapprunner.local

**Database:** PostgreSQL · aisdlc_c8430fae8d52

**Version:** 5d5bdba81c7f

**Commit:** `5d5bdba`

**Finished:** 2026-12-11
<!-- sdlc:auto:end live -->

<!-- sdlc:auto:start topology -->
```mermaid
graph LR
  n_Web_SPA_Hosting["Web SPA Hosting<br/>AWS S3 + CloudFront"]
  n_API_Service["API Service<br/>AWS App Runner"]
  n_Database["Database<br/>AWS RDS for PostgreSQL 16"]
  n_Web_SPA_Hosting -->|"HTTPS"| n_API_Service
  n_API_Service -->|"TLS (PostgreSQL wire)"| n_Database
```
<!-- sdlc:auto:end topology -->

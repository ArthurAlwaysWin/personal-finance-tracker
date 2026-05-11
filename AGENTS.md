# Personal Finance Tracker

GSD-managed project. See `.planning/` for full context.

- **PROJECT.md**: Project overview and core value
- **REQUIREMENTS.md**: v1 requirements (32 items, 5 phases)
- **ROADMAP.md**: Phase structure and success criteria
- **config.json**: Workflow preferences (YOLO, standard granularity, parallel)

## Current Focus

**Phase 1: Backend Foundation & Data Model** — Financial data CRUD via REST API with correct monetary precision and data integrity.

## GSD Workflow

This file enforces GSD conventions. All development goes through phases:

1. `/gsd-discuss-phase [N]` — clarify approach
2. `/gsd-plan-phase [N]` — create execution plan
3. `/gsd-execute-phase [N]` — implement

**Rule:** Never skip planning. Never modify files without a plan. Always commit atomically per plan. Always reply the user using Simplified Chinese by default.

After completing each phase, a report must be written and saved in the ./docs/phase-report directory.

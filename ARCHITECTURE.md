# Project architecture

The Android app stays in one Gradle module and uses four source boundaries so new work can be added without scattering changes.

```text
com.thept.app/
├── core/       Shared app infrastructure: DI, navigation, theme, UI components, utilities
├── data/       Room, remote clients, entity mappers, and repository implementations
├── domain/     Business models, repository contracts, and use cases
└── features/   Dashboard, exercise, food, onboarding, profile, and weight UI/state
```

## Dependency direction

- Feature screens and view models call domain use cases and repository contracts.
- Data repositories implement domain contracts. Room entities, DAOs, and network DTOs stay inside `data`.
- `core/di` is the composition root that connects feature view models to domain and data implementations.
- Shared Compose components belong in `core/ui/components`; feature-only UI stays with its feature.

## Adding a feature

1. Add the screen and view model under `features/<feature-name>`.
2. Put business rules and use cases under `domain`; keep UI state and Android APIs out of domain models.
3. Add storage/network details under `data`, then bind them in `core/di`.
4. If a Room entity changes, add an additive migration in `data/local/migration` and retain the exported schema in `app/schemas`.

Bundled food catalog records are kept in `data/local/seed`, separate from the Room database declaration. The app currently builds as one module; split Gradle modules only when build time or team boundaries justify the extra dependency configuration.

# common.dependencies — Planned Structure

```
common.dependencies/
├── pom.xml
└── STRUCTURE.md
```

## pom.xml Responsibilities

- `packaging: pom`
- `dependencyManagement` section importing `spring-boot-dependencies` 4.0.6
- Internal module version entries for `com.enterprise.framework:*`
- Properties: `java.version`, `spring-boot.version`, `revision`, third-party pins

## No Source Code

This module contains zero Java source files.

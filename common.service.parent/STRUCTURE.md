# common.service.parent — Planned Structure

```
common.service.parent/
├── pom.xml
└── STRUCTURE.md
```

## pom.xml Responsibilities

- Maven `<parent>`: `spring-boot-starter-parent` 4.0.6
- `dependencyManagement` import: `common.dependencies`
- `pluginManagement` import: `common.build.tools`
- Default properties: encoding UTF-8, `${revision}` alignment
- Profile imports: `native`, `aot`, `ci`

## No Source Code

This module contains zero Java source files.

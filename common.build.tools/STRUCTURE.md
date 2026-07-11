# common.build.tools — Planned Structure

```
common.build.tools/
├── pom.xml
├── src/
│   └── main/
│       └── resources/
│           └── checkstyle/
│               └── enterprise-checkstyle.xml
└── STRUCTURE.md
```

## pom.xml Responsibilities

- `packaging: pom`
- `pluginManagement` for compiler, enforcer, surefire, failsafe, flatten, spring-boot, native-image
- Profiles: `native`, `aot`, `ci`, `coverage`

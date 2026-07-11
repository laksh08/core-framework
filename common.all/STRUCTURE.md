# common.all — Planned Structure

```
common.all/
├── pom.xml
├── STRUCTURE.md
└── src/
    ├── main/
    │   ├── java/com/enterprise/framework/all/
    │   │   └── config/
    │   │       ├── FrameworkAllAutoConfiguration.java
    │   │       └── package-info.java
    │   └── resources/
    │       └── META-INF/
    │           └── spring/
    │               └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    └── test/
        └── java/com/enterprise/framework/all/
            └── config/
```

## Maven Classifiers

| Classifier | Additional Dependency |
|---|---|
| (none) | core + logging + core.service |
| `rest` | + common.rest.service |
| `soap` | + common.soap.service |
| `full` | + rest + soap (discouraged) |

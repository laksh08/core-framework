# Enterprise Framework Benchmarks

JMH microbenchmarks for performance-sensitive framework components.

## Prerequisites

- Java 25
- Framework modules built (`./mvnw install` from repository root)

## Build

```bash
./mvnw -pl benchmarks package
```

## Run benchmarks

```bash
java -jar benchmarks/target/benchmarks.jar -wi 2 -i 3 -f 1
```

Or run a specific benchmark class:

```bash
./mvnw -pl benchmarks exec:java \
  -Dexec.mainClass="org.openjdk.jmh.Main" \
  -Dexec.args="HeaderValidatorBenchmark -wi 1 -i 2"
```

## Included benchmarks

| Class | Measures |
|---|---|
| `HeaderValidatorBenchmark` | `HeaderValidator.buildContext()` throughput |

## Adding benchmarks

1. Create a class in `src/main/java` annotated with `@Benchmark`
2. Add JMH processor dependency (already configured in `pom.xml`)
3. Run `mvn package` and execute the shaded or classpath benchmark

See [docs/guides/BEST-PRACTICES.md](../docs/guides/BEST-PRACTICES.md) for performance testing guidance.

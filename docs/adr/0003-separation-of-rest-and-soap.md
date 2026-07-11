# ADR-0003: Separation of REST and SOAP Transport

## Status

Accepted

## Context

REST (Jackson, Spring MVC, OpenAPI) and SOAP (JAXB, Spring-WS, XML security) have incompatible native-image metadata requirements and conflicting transitive dependencies. Fewer than 10% of services need both.

## Decision

- `common.rest.service` and `common.soap.service` are **sibling modules** depending only on `common.core.service`
- Neither transport module depends on the other
- Services requiring both protocols declare both dependencies explicitly (rare case)
- `common.all:full` classifier exists but is **discouraged** for production

## Consequences

- Positive: REST services avoid ~15MB JAXB/XML stack; SOAP services avoid WebMVC/OpenAPI
- Negative: Dual-protocol services manage two dependencies — acceptable rarity
- Native-image reachability metadata maintained per transport module

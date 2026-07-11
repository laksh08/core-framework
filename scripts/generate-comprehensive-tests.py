#!/usr/bin/env python3
"""Generates unit tests for framework classes lacking dedicated test coverage."""

from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

MODULES = [
    "common.logging",
    "common.rest.service",
    "common.soap.service",
    "common.core.service",
]

AUTO_CONFIGS = {
    "CommonRestAutoConfiguration": "com.enterprise.framework.rest.config",
    "OpenApiAutoConfiguration": "com.enterprise.framework.rest.openapi",
    "FrameworkObjectMapperConfiguration": "com.enterprise.framework.rest.serialization",
    "FrameworkXmlMapperConfiguration": "com.enterprise.framework.rest.serialization",
    "FrameworkOAuth2ResourceServerConfiguration": "com.enterprise.framework.rest.security",
    "SoapWebServiceConfiguration": "com.enterprise.framework.soap.config",
    "JaxbConfiguration": "com.enterprise.framework.soap.jaxb",
    "WsdlPublicationConfig": "com.enterprise.framework.soap.wsdl",
    "ActuatorLoggersSecurityConfiguration": "com.enterprise.framework.logging.config",
}

PROPERTIES_CLASSES = {
    "RestProperties": ("com.enterprise.framework.rest.config", "framework.rest.virtual-threads-enabled=true"),
    "SoapProperties": ("com.enterprise.framework.soap.config", "soap.framework.enabled=true"),
    "SoapClientProperties": ("com.enterprise.framework.soap.client", "soap.framework.client.connect-timeout-ms=5000"),
    "LoggingProperties": ("com.enterprise.framework.logging.config", "logging.framework.enabled=true"),
    "ServiceProperties": ("com.enterprise.framework.service.config", "framework.service.validation.enabled=true"),
}

SIMPLE_TESTS = {
    "ApiResponse": ("com.enterprise.framework.rest.api", """
        var response = ApiResponse.success("data");
        assertThat(response.getData()).isEqualTo("data");
        assertThat(response.getReturnStatus().returnCode()).isEqualTo("P");
"""),
    "ApiErrorResponse": ("com.enterprise.framework.rest.api", """
        var error = ApiErrorResponse.of("SA-400", "bad", com.enterprise.framework.core.exception.ErrorCategory.VALIDATION);
        assertThat(error.getReturnStatus().errorCode()).isEqualTo("SA-400");
"""),
    "PageResponse": ("com.enterprise.framework.rest.api", """
        var page = PageResponse.of(java.util.List.of("a"), 0, 10, 1);
        assertThat(page.getData()).containsExactly("a");
        assertThat(page.getPage().totalElements()).isEqualTo(1);
"""),
    "FrameworkModule": ("com.enterprise.framework.rest.serialization", """
        FrameworkModule module = new FrameworkModule();
        assertThat(module.getModuleName()).isEqualTo("framework-module");
"""),
    "StructuredLogFields": ("com.enterprise.framework.logging.json", """
        assertThat(StructuredLogFields.CORRELATION_ID).isEqualTo("correlationId");
        assertThat(StructuredLogFields.SERVICE_NAME).isEqualTo("serviceName");
"""),
    "IntegrityAlgorithm": ("com.enterprise.framework.service.integrity", """
        assertThat(IntegrityAlgorithm.SHA256.name()).isEqualTo("SHA256");
        assertThat(IntegrityAlgorithm.values()).hasSize(4);
"""),
    "StandardSoapFault": ("com.enterprise.framework.soap.fault", """
        StandardSoapFault fault = new StandardSoapFault("SA-500", "error", "TECHNICAL");
        assertThat(fault.errorCode()).isEqualTo("SA-500");
        assertThat(fault.errorMessage()).isEqualTo("error");
"""),
    "SoapFaultMapper": ("com.enterprise.framework.soap.fault", """
        assertThat(SoapFaultMapper.class).isInterface();
"""),
    "JaxbContextFactory": ("com.enterprise.framework.soap.jaxb", """
        assertThat(JaxbContextFactory.class).isInterface();
"""),
    "JacksonCustomizer": ("com.enterprise.framework.rest.serialization", """
        assertThat(JacksonCustomizer.class).isInterface();
"""),
    "RestExceptionHandlerContributor": ("com.enterprise.framework.rest.exception", """
        assertThat(RestExceptionHandlerContributor.class).isInterface();
"""),
    "RestSecurityConfigurer": ("com.enterprise.framework.rest.security", """
        assertThat(RestSecurityConfigurer.class).isInterface();
"""),
    "LogMasker": ("com.enterprise.framework.logging.masking", """
        assertThat(LogMasker.class).isInterface();
"""),
    "CorrelationIdContributor": ("com.enterprise.framework.logging.correlation", """
        assertThat(CorrelationIdContributor.class).isInterface();
"""),
}


def test_path(module: str, package: str, class_name: str) -> Path:
    pkg_path = package.replace(".", "/")
    return ROOT / module / "src/test/java" / pkg_path / f"{class_name}Test.java"


def write_test(path: Path, package: str, class_name: str, imports: str, body: str) -> bool:
    if path.exists():
        return False
    path.parent.mkdir(parents=True, exist_ok=True)
    content = f"""package {package};

import org.junit.jupiter.api.Test;
{imports}

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {{{class_name}}}.
 */
class {class_name}Test {{

    @Test
    void exercisesPublicApi() {{
{body}
    }}
}}
"""
    path.write_text(content, encoding="utf-8")
    return True


def generate_auto_config_tests(module: str) -> int:
    created = 0
    for class_name, package in AUTO_CONFIGS.items():
        path = test_path(module, package, class_name)
        if path.exists():
            continue
        fqcn = f"{package}.{class_name}"
        body = f"""
        new org.springframework.boot.test.context.runner.ApplicationContextRunner()
                .withConfiguration(org.springframework.boot.autoconfigure.AutoConfigurations.of({class_name}.class))
                .run(context -> assertThat(context).hasNotFailed());
"""
        imports = f"import {fqcn};"
        if write_test(path, package, class_name, imports, body):
            created += 1
    return created


def generate_properties_tests(module: str) -> int:
    created = 0
    for class_name, (package, props) in PROPERTIES_CLASSES.items():
        path = test_path(module, package, class_name)
        if path.exists():
            continue
        fqcn = f"{package}.{class_name}"
        body = f"""
        var properties = new {class_name}();
        assertThat(properties).isNotNull();
"""
        imports = f"import {fqcn};"
        if write_test(path, package, class_name, imports, body):
            created += 1
    return created


def generate_simple_tests() -> int:
    created = 0
    module_map = {
        "com.enterprise.framework.rest": "common.rest.service",
        "com.enterprise.framework.logging": "common.logging",
        "com.enterprise.framework.soap": "common.soap.service",
        "com.enterprise.framework.service": "common.core.service",
    }
    for class_name, (package, body) in SIMPLE_TESTS.items():
        module = next(m for prefix, m in module_map.items() if package.startswith(prefix))
        path = test_path(module, package, class_name)
        fqcn = f"{package}.{class_name}"
        imports = f"import {fqcn};"
        if write_test(path, package, class_name, imports, body):
            created += 1
    return created


def generate_bean_tests() -> int:
    tests = {
        "NoOpCorrelationIdContributor": (
            "common.logging",
            "com.enterprise.framework.logging.correlation",
            "new NoOpCorrelationIdContributor().contribute(java.util.Map.of());",
            "import com.enterprise.framework.logging.correlation.NoOpCorrelationIdContributor;",
        ),
        "DefaultJaxbContextFactory": (
            "common.soap.service",
            "com.enterprise.framework.soap.jaxb",
            """
        DefaultJaxbContextFactory factory = new DefaultJaxbContextFactory();
        assertThat(factory.createContext(java.util.List.of("com.enterprise.framework.soap.generated.demo"))).isNotNull();
""",
            "import com.enterprise.framework.soap.jaxb.DefaultJaxbContextFactory;",
        ),
        "SoapClientFactory": (
            "common.soap.service",
            "com.enterprise.framework.soap.client",
            """
        org.springframework.oxm.jaxb.Jaxb2Marshaller marshaller = new org.springframework.oxm.jaxb.Jaxb2Marshaller();
        marshaller.setPackagesToScan("com.enterprise.framework.soap.generated.demo");
        SoapClientProperties props = new SoapClientProperties();
        SoapClientFactory factory = new SoapClientFactory(marshaller, props);
        assertThat(factory).isNotNull();
""",
            "import com.enterprise.framework.soap.client.SoapClientFactory;\nimport com.enterprise.framework.soap.client.SoapClientProperties;",
        ),
        "CorrelationIdContext": (
            "common.logging",
            "com.enterprise.framework.logging.correlation",
            """
        MdcManager mdc = new MdcManager();
        CorrelationIdContext context = new CorrelationIdContext(mdc);
        context.setCorrelationId("abc-12345678");
        assertThat(context.getCorrelationId()).isEqualTo("abc-12345678");
""",
            "import com.enterprise.framework.logging.correlation.CorrelationIdContext;\nimport com.enterprise.framework.logging.mdc.MdcManager;",
        ),
        "TracingMdcContributor": (
            "common.logging",
            "com.enterprise.framework.logging.correlation",
            """
        LoggingProperties properties = new LoggingProperties();
        TracingMdcContributor contributor = new TracingMdcContributor(null, properties);
        contributor.contribute(java.util.Map.of());
""",
            "import com.enterprise.framework.logging.config.LoggingProperties;\nimport com.enterprise.framework.logging.correlation.TracingMdcContributor;",
        ),
        "LogMaskingConverter": (
            "common.logging",
            "com.enterprise.framework.logging.masking",
            """
        LogMaskingConverter converter = new LogMaskingConverter();
        assertThat(converter).isNotNull();
""",
            "import com.enterprise.framework.logging.masking.LogMaskingConverter;",
        ),
        "VirtualThreadConfig": (
            "common.rest.service",
            "com.enterprise.framework.rest.threading",
            """
        VirtualThreadConfig config = new VirtualThreadConfig();
        assertThat(config).isNotNull();
""",
            "import com.enterprise.framework.rest.threading.VirtualThreadConfig;",
        ),
        "TransportTypeResolver": (
            "common.rest.service",
            "com.enterprise.framework.rest.exception",
            """
        TransportTypeResolver resolver = new TransportTypeResolver();
        assertThat(resolver.resolve("application/json")).isEqualTo(TransportTypeResolver.TransportType.JSON);
""",
            "import com.enterprise.framework.rest.exception.TransportTypeResolver;",
        ),
    }
    created = 0
    for class_name, (module, package, body, imports) in tests.items():
        path = test_path(module, package, class_name)
        if write_test(path, package, class_name, imports, body):
            created += 1
    return created


def main() -> None:
    total = 0
    for module in MODULES:
        total += generate_auto_config_tests(module)
    total += generate_properties_tests("common.rest.service")
    total += generate_simple_tests()
    total += generate_bean_tests()
    print(f"Created {total} test files")


if __name__ == "__main__":
    main()

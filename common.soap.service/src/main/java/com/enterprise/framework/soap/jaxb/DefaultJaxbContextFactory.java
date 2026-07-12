package com.enterprise.framework.soap.jaxb;

import com.enterprise.framework.soap.config.SoapProperties;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

import java.util.List;
import java.util.ServiceLoader;
import java.util.stream.Collectors;

/**
 * Default JAXB context factory supporting multiple packages.
 */
public class DefaultJaxbContextFactory implements JaxbContextFactory {

  @Override
  public JAXBContext create(List<String> packages) throws JAXBException {
    String contextPath = packages.stream().collect(Collectors.joining(":"));
    return JAXBContext.newInstance(contextPath);
  }

  public static Jaxb2Marshaller marshaller(SoapProperties properties) throws JAXBException {
    Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
    marshaller.setPackagesToScan(properties.getJaxbPackages().toArray(String[]::new));
    return marshaller;
  }

  public static List<JaxbContextFactory> loadSpiFactories() {
    return ServiceLoader.load(JaxbContextFactory.class).stream()
        .map(ServiceLoader.Provider::get)
        .toList();
  }
}

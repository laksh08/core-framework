package com.enterprise.framework.soap.jaxb;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;

import java.util.List;

/**
 * SPI for creating JAXB contexts across multiple packages and episodes.
 */
public interface JaxbContextFactory {

    JAXBContext create(List<String> packages) throws JAXBException;
}

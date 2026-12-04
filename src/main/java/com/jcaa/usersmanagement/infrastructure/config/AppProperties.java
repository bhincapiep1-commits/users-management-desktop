package com.jcaa.usersmanagement.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

public final class AppProperties {

  private static final String PROPERTIES_FILE = "application.properties";
  private static final String EXAMPLE_FILE = "application.properties.example";

  private final Properties properties;

  public AppProperties() {
    this(openPropertiesStream());
  }

  private static InputStream openPropertiesStream() {
    final ClassLoader loader = AppProperties.class.getClassLoader();
    InputStream stream = loader.getResourceAsStream(PROPERTIES_FILE);

    if (stream == null) {
      stream = loader.getResourceAsStream(EXAMPLE_FILE);
    }

    return stream;
  }

  AppProperties(final InputStream stream) {
    this.properties = doLoad(stream);
  }

  private static Properties doLoad(final InputStream stream) {
    Objects.requireNonNull(stream, "Configuration file not found: " + PROPERTIES_FILE);
    final Properties props = new Properties();

    try (stream) {
      props.load(stream);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }

    return props;
  }

  public String get(final String key) {
    final String value = properties.getProperty(key);
    Objects.requireNonNull(value, "Property not found in configuration: " + key);
    return value;
  }

  public int getInt(final String key) {
    return Integer.parseInt(get(key));
  }
}

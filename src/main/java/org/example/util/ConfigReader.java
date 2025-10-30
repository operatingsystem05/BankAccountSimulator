package main.java.org.example.util;

import java.io.InputStream;
import java.util.Properties;

public class ConfigReader
{
    private static final Properties props = new Properties();

    static
    {
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties"))
        {
            if (input == null)
            {
                throw new RuntimeException("config.properties file not found in resources folder");
            }
            props.load(input);
        }
        catch (Exception e)
        {
            throw new RuntimeException("Failed to load config.properties: " + e.getMessage());
        }
    }

    public static String get(String key)
    {
        return props.getProperty(key);
    }
}

package com.example.inventario_hib;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import java.util.Map;

public class HibernateUtil {
    /**
     * Atributos de la clase.
     */
    private static StandardServiceRegistry registry;
    private static SessionFactory sessionFactory;

    /** URL por defecto si no se define INVENTARIO_DB_URL (MySQL local de desarrollo). */
    static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/inventario_hib";

    /**
     * Credenciales de la base de datos desde variables de entorno, nunca escritas en el código.
     * @param env variables de entorno (System.getenv() en la aplicación).
     * @return ajustes de conexión de Hibernate.
     * @throws IllegalStateException si falta INVENTARIO_DB_USER o INVENTARIO_DB_PASSWORD
     *         (el mensaje nombra la variable, nunca su valor).
     */
    static Map<String, String> connectionSettings(Map<String, String> env) {
        String url = env.getOrDefault("INVENTARIO_DB_URL", "");
        return Map.of(
                "hibernate.connection.url", url.isBlank() ? DEFAULT_URL : url,
                "hibernate.connection.username", required(env, "INVENTARIO_DB_USER"),
                // Puede estar vacía (MySQL local sin contraseña), pero tiene que estar definida.
                "hibernate.connection.password", required(env, "INVENTARIO_DB_PASSWORD"));
    }

    private static String required(Map<String, String> env, String name) {
        String value = env.get(name);
        if (value == null) {
            throw new IllegalStateException("Falta la variable de entorno " + name
                    + ". Define INVENTARIO_DB_USER e INVENTARIO_DB_PASSWORD (ver .env.example).");
        }
        return value;
    }

    /**
     * Metodo para obtener la sesión de Hibernate.
     * @return Sesión de Hibernate.
     */
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                // Create registry
                registry = new StandardServiceRegistryBuilder().configure()
                        .applySettings(new java.util.HashMap<String, Object>(connectionSettings(System.getenv())))
                        .build();

                // Create MetadataSources
                MetadataSources sources = new MetadataSources(registry);

                // Create Metadata
                Metadata metadata = sources.getMetadataBuilder().build();

                // Create SessionFactory
                sessionFactory = metadata.getSessionFactoryBuilder().build();

            } catch (Exception e) {
                e.printStackTrace();
                if (registry != null) {
                    StandardServiceRegistryBuilder.destroy(registry);
                }
            }
        }
        return sessionFactory;
    }

    /**
     * Metodo para cerrar la sesión de Hibernate.
     */
    public static void shutdown() {
        if (registry != null) {
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }
}

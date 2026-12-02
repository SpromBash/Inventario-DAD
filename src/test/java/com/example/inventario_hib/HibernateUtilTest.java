package com.example.inventario_hib;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HibernateUtilTest {

    @Test
    void readsCredentialsFromEnvironment() {
        Map<String, String> s = HibernateUtil.connectionSettings(Map.of(
                "INVENTARIO_DB_URL", "jdbc:mysql://db:3306/x",
                "INVENTARIO_DB_USER", "inventario",
                "INVENTARIO_DB_PASSWORD", "s3cret-value"));
        assertEquals("jdbc:mysql://db:3306/x", s.get("hibernate.connection.url"));
        assertEquals("inventario", s.get("hibernate.connection.username"));
        assertEquals("s3cret-value", s.get("hibernate.connection.password"));
    }

    @Test
    void defaultsUrlAndAllowsEmptyPassword() {
        Map<String, String> s = HibernateUtil.connectionSettings(Map.of(
                "INVENTARIO_DB_USER", "root", "INVENTARIO_DB_PASSWORD", ""));
        assertEquals(HibernateUtil.DEFAULT_URL, s.get("hibernate.connection.url"));
        assertEquals("", s.get("hibernate.connection.password"));
    }

    @Test
    void missingVariableFailsWithClearMessageWithoutValues() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () ->
                HibernateUtil.connectionSettings(Map.of("INVENTARIO_DB_USER", "s3cret-user")));
        assertTrue(e.getMessage().contains("INVENTARIO_DB_PASSWORD"));
        assertFalse(e.getMessage().contains("s3cret-user"));
    }
}

package com.praktikum.whitebox.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Test Class Kategori untuk 100% Coverage")
public class KategoriTest {

    @Test
    @DisplayName("Test Constructor, Getters, Setters, dan ToString")
    void testKategoriProperties() {
        // 1. Test constructor kosong
        Kategori k1 = new Kategori();
        assertNotNull(k1);

        // 2. Test setters
        k1.setKode("KODEA");
        k1.setNama("Nama A");
        k1.setDeskripsi("Desc A");
        k1.setAktif(false); // Men-cover setAktif

        // 3. Test getters
        assertEquals("KODEA", k1.getKode());
        assertEquals("Nama A", k1.getNama());
        assertEquals("Desc A", k1.getDeskripsi());
        assertFalse(k1.isAktif()); // Men-cover isAktif

        // 4. Test constructor penuh (otomatis set aktif=true) dan toString
        Kategori k2 = new Kategori("KODEB", "Nama B", "Desc B");
        assertTrue(k2.isAktif());
        assertTrue(k2.toString().contains("KODEB"));
    }

    @Test
    @DisplayName("Test equals dan hashCode")
    void testEqualsAndHashCode() {
        Kategori k1 = new Kategori("KODE_SAMA", "Nama A", "Deskripsi A");
        Kategori k2 = new Kategori("KODE_SAMA", "Nama B", "Deskripsi B");
        Kategori k3 = new Kategori("KODE_BEDA", "Nama A", "Deskripsi A");

        // Meng-cover equals(this == o)
        assertTrue(k1.equals(k1));
        // Meng-cover equals(o == null || getClass() != o.getClass())
        assertFalse(k1.equals(null));
        assertFalse(k1.equals(new Object()));

        // Kode Sama (equals = true)
        assertTrue(k1.equals(k2));
        assertEquals(k1.hashCode(), k2.hashCode());

        // Kode Beda (equals = false)
        assertFalse(k1.equals(k3));
    }
}
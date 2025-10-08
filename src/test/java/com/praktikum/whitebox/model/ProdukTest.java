package com.praktikum.whitebox.model;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName ("Test Class Produk White Box Testing")
public class ProdukTest {
    private Produk produk;

    @BeforeEach
    void setup() {
        produk =
                new Produk ("PROD001",
                        "Laptop Gaming",
                        "Elektronik",
                        15000000,
                        10,
                        5);
    }

    @Test
    @DisplayName("Test status stok stok aman")
    void testStokAman() {
        produk.setStok (10);
        produk.setStokMinimum (5);
        assertTrue (produk.isStokAman());
        assertFalse (produk.isStokMenipis());
        assertFalse (produk.isStokHabis());
    }

    @Test
    @DisplayName("Test status stok stok menipis")
    void testStokMenipis() {
        produk.setStok (5);
        produk.setStokMinimum (5);
        assertFalse (produk.isStokAman());
        assertTrue (produk.isStokMenipis());
        assertFalse (produk.isStokHabis());
    }

    @Test
    @DisplayName ("Test status stok stok habis")
    void testStokHabis() {
        produk.setStok(0);
        produk.setStokMinimum (5);
        assertFalse (produk.isStokAman());
        assertFalse (produk.isStokMenipis());
        assertTrue(produk.isStokHabis());
    }

    @ParameterizedTest
    @DisplayName ("Test kurangi stok dengan berbagai nilai")
    @CsvSource({
            "5, 5", // kurangi 5 dari 10, sisa 5
            "3, 7", // kurangi 3 dari 10, sisa 7
            "10, 0" // kurangi semua stok
    })
    void testKurangiStokValid (int jumlah, int expectedStok) {
        produk.kurangiStok (jumlah);
        assertEquals (expectedStok, produk.getStok());
    }

    @Test
    @DisplayName("Test kurangi stok jumlah negatif")
    void testKurangiStokNegatif() {
        Exception exception =
                assertThrows (IllegalArgumentException.class, ()
                        -> {
                    produk.kurangiStok(-5);
                });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    @Test
    @DisplayName("Test kurangi stok stok tidak mencukupi")
    void testKurangiStokTidakMencukupi() {
        Exception exception =
                assertThrows (IllegalArgumentException.class, () -> {
                    produk.kurangiStok (15);
                });
        assertEquals("Stok tidak mencukupi", exception.getMessage());
    }

    @Test
    @DisplayName("Test tambah stok valid")
    void testTambahStokValid() {
        produk.tambahStok (5);
        assertEquals (15, produk.getStok());
    }

    @Test
    @DisplayName("Test tambah stok jumlah negatif")
    void testTambahStokNegatif () {
        Exception exception =
                assertThrows (IllegalArgumentException.class, () -> {
                    produk.tambahStok (-5);
                });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    @ParameterizedTest
    @DisplayName("Test hitung total harga")
    @CsvSource({
            "1, 15000000",
            "2, 30000000",
            "5, 75000000"
    })
    void testHitungTotalHarga (int jumlah, double expectedTotal) {
        double total = produk.hitungTotalHarga (jumlah);
        assertEquals (expectedTotal, total, 0.001);
    }

    @Test
    @DisplayName("Test hitung total harga jumlah negatif")
    void testHitungTotalHargaNegatif () {
        Exception exception =
                assertThrows (IllegalArgumentException.class, () -> {
                    produk.hitungTotalHarga (-1);
                });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    @Test
    @DisplayName("Test equals dan hashCode")
    void testEqualsAndHashCode() {
        Produk produk1 = new Produk ("PROD001", "Laptop", "Elektronik",
                1000000, 5, 2);
        Produk produk2 = new Produk ("PROD001", "Laptop Baru",
                "Elektronik", 1200000, 3, 1);
        Produk produk3 = new Produk ("PROD002", "Mouse", "Elektronik",
                50000, 10, 5);
        assertEquals (produk1, produk2); // kode sama
        assertNotEquals (produk1, produk3); // kode berbeda
        assertEquals (produk1.hashCode(), produk2.hashCode());
    }
    // Lokasi: src/test/java/com/praktikum/whitebox/model/ProdukTest.java
// Tambahkan di dalam class ProdukTest { ... }

    @Test
    @DisplayName("Test Constructor Kosong, Getters, Setters, dan ToString")
    void testGettersAndSettersAndToString() {
        // 1. Test constructor kosong (Men-cover missed method)
        Produk p1 = new Produk();
        assertNotNull(p1);

        // 2. Test setters (Memastikan setiap setter dieksekusi)
        p1.setKode("CODE01");
        p1.setNama("Nama Baru");
        p1.setKategori("CAT01");
        p1.setHarga(100.0);
        p1.setStok(20);
        p1.setStokMinimum(5);
        p1.setAktif(false);

        // 3. Test getters (Memastikan setiap getter dieksekusi)
        assertEquals("CODE01", p1.getKode());
        assertEquals("Nama Baru", p1.getNama());
        assertEquals("CAT01", p1.getKategori());
        assertEquals(100.0, p1.getHarga());
        assertEquals(20, p1.getStok());
        assertEquals(5, p1.getStokMinimum());
        assertFalse(p1.isAktif()); // Men-cover isAktif (getter)

        // 4. Test toString (Men-cover missed method)
        assertTrue(p1.toString().contains("CODE01"));
    }

}
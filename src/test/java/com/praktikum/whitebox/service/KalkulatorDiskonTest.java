package com.praktikum.whitebox.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Test Kalkulator Diskon Path Coverage")
public class KalkulatorDiskonTest {
    private KalkulatorDiskon kalkulatorDiskon;

    @BeforeEach
    void setup() {
        kalkulatorDiskon = new KalkulatorDiskon();
    }

    // ----------------------------------------------------
    // 1. hitungDiskon (Mencakup Path Coverage, Boundary, dan Max Diskon)
    // ----------------------------------------------------

    @ParameterizedTest
    @DisplayName("Test hitung diskon berbagai kombinasi kuantitas dan tipe pelanggan")
    @CsvSource({
            // kuantitas, tipePelanggan, expectedDiskon
            "1, 'BARU', 20.0",        // Q: <5 (0%) + P: BARU (2%) = 2%
            "5, 'BARU', 350.0",       // Q: 5 (5%) + P: BARU (2%) = 7%
            "10, 'REGULER', 1500.0",  // Q: 10 (10%) + P: REGULER (5%) = 15%
            "50, 'PREMIUM', 12500.0", // Q: 50 (15%) + P: PREMIUM (10%) = 25%
            "100, 'PREMIUM', 30000.0",// Q: 100 (20%) + P: PREMIUM (10%) = 30% (MAX)
            "200, 'PREMIUM', 60000.0",// Q: >100 (20%) + P: PREMIUM (10%) = 30% (MAX)
            "1, 'NONE', 0.0",         // Q: <5 (0%) + P: NONE (0%) = 0% (Men-cover path 0%)
            "200, 'LAIN', 40000.0"    // Q: >100 (20%) + P: LAIN (0%) = 20%
    })
    void testHitungDiskonVariousCases(int kuantitas, String tipePelanggan, double expectedDiskon) {
        double harga = 1000;
        double diskon = kalkulatorDiskon.hitungDiskon(harga, kuantitas, tipePelanggan);
        assertEquals(expectedDiskon, diskon, 0.001);
    }

    @Test
    @DisplayName("Test hitung diskon parameter invalid")
    void testHitungDiskonInvalidParameters() {
        // Harga nol atau negatif
        assertThrows(IllegalArgumentException.class, () -> {
            kalkulatorDiskon.hitungDiskon(0, 5, "REGULER");
        }, "Harga nol harus melempar exception");

        // Kuantitas nol atau negatif
        assertThrows(IllegalArgumentException.class, () -> {
            kalkulatorDiskon.hitungDiskon(1000, 0, "REGULER");
        }, "Kuantitas nol harus melempar exception");

        // Memastikan pesan exception-nya sama (Men-cover missed branch di exception)
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            kalkulatorDiskon.hitungDiskon(-100, -5, "REGULER");
        });
        assertEquals("Harga dan kuantitas harus positif", exception.getMessage());
    }

    @Test
    @DisplayName("Test boundary values untuk kuantitas diskon")
    void testBoundaryValuesKuantitas() {
        double harga = 1000;
        // 4 -> 5 (0% -> 5%)
        assertTrue(kalkulatorDiskon.hitungDiskon(harga, 5, "NONE") > kalkulatorDiskon.hitungDiskon(harga, 4, "NONE"));
        // 9 -> 10 (5% -> 10%)
        assertTrue(kalkulatorDiskon.hitungDiskon(harga, 10, "NONE") > kalkulatorDiskon.hitungDiskon(harga, 9, "NONE"));
        // 49 -> 50 (10% -> 15%)
        assertTrue(kalkulatorDiskon.hitungDiskon(harga, 50, "NONE") > kalkulatorDiskon.hitungDiskon(harga, 49, "NONE"));
        // 99 -> 100 (15% -> 20%)
        assertTrue(kalkulatorDiskon.hitungDiskon(harga, 100, "NONE") > kalkulatorDiskon.hitungDiskon(harga, 99, "NONE"));
    }

    // ----------------------------------------------------
    // 2. hitungHargaSetelahDiskon
    // ----------------------------------------------------

    @Test
    @DisplayName("Test hitung harga setelah diskon")
    void testHitungHargaSetelahDiskon() {
        double harga = 1000;
        int kuantitas = 10;
        String tipePelanggan = "REGULER";
        // Diskon seharusnya 15% (10% Q + 5% P)
        double hargaSetelahDiskon = kalkulatorDiskon.hitungHargaSetelahDiskon(harga, kuantitas, tipePelanggan);
        double expectedTotal = 1000 * 10;
        double expectedDiskon = expectedTotal * 0.15;
        double expectedHargaAkhir = expectedTotal - expectedDiskon; // 8500
        assertEquals(expectedHargaAkhir, hargaSetelahDiskon, 0.001);
    }

    // Test hitungHargaSetelahDiskon dengan input invalid (Memastikan exception diteruskan)
    @Test
    @DisplayName("Test hitung harga setelah diskon dengan input invalid")
    void testHitungHargaSetelahDiskonInvalid() {
        assertThrows(IllegalArgumentException.class, () -> {
            kalkulatorDiskon.hitungHargaSetelahDiskon(1000, 0, "REGULER");
        });
    }

    // ----------------------------------------------------
    // 3. getKategoriDiskon (Mencakup Boundary Coverage di if/else if)
    // ----------------------------------------------------

    @ParameterizedTest
    @DisplayName("Test kategori diskon berdasarkan persentase")
    @CsvSource({
            "0.0, 'TANPA DISKON'",     // Boundary: 0
            "0.09, 'DISKON RINGAN'",   // Boundary: < 0.10
            "0.10, 'DISKON SEDANG'",   // Boundary: 0.10
            "0.19, 'DISKON SEDANG'",   // Boundary: < 0.20
            "0.20, 'DISKON BESAR'",    // Boundary: 0.20 (else)
            "0.30, 'DISKON BESAR'"     // Boundary: Max
    })
    void testGetKategoriDiskon(double persentaseDiskon, String expectedKategori) {
        String kategori = kalkulatorDiskon.getKategoriDiskon(persentaseDiskon);
        assertEquals(expectedKategori, kategori);
    }
}
package com.praktikum.whitebox.util;

import com.praktikum.whitebox.model.Kategori;
import com.praktikum.whitebox.model.Produk;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Test ValidationUtils untuk Code Coverage 100%")
public class ValidationUtilsTest {

    private String handleNull(String s) {
        return "null".equalsIgnoreCase(s) ? null : s;
    }

    // ----------------------------------------------------
    // 1. Tests untuk isValidKodeProduk dan isValidNama (Termasuk trim().isEmpty() branch)
    // ----------------------------------------------------

    @ParameterizedTest
    @DisplayName("Kode Produk: Uji Positif, Negatif (null/kosong/trim) dan Boundary")
    @CsvSource({
            "null, false",
            "'', false",
            "'  ', false",        // Meng-cover trim().isEmpty()
            "ABC, true",
            "A234567890, true",   // Panjang = 10
            "A234567890B, false"  // Panjang > 10
    })
    void testIsValidKodeProduk(String kode, boolean expected) {
        assertEquals(expected, ValidationUtils.isValidKodeProduk(handleNull(kode)));
    }

    @ParameterizedTest
    @DisplayName("Nama: Uji Positif, Negatif (null/kosong/trim) dan Boundary")
    @CsvSource({
            "null, false",
            "'', false",
            "'  ', false",           // Meng-cover trim().isEmpty()
            "'A', false",            // Panjang < 3
            "ABC, true",             // Panjang = 3
            "Valid Nama, true",
            "x101, false"            // Panjang > 100
    })
    void testIsValidNama_BoundaryAndInvalid(String nama, boolean expected) {
        String actualNama = handleNull(nama);
        if ("x101".equals(nama)) {
            actualNama = "x".repeat(101); // string 101 karakter
        }
        assertEquals(expected, ValidationUtils.isValidNama(actualNama));
    }


    // ----------------------------------------------------
    // 2. Tests untuk isValidHarga, isValidStok, isValidPersentase, isValidKuantitas
    // ----------------------------------------------------

    @ParameterizedTest
    @DisplayName("Harga: Uji Boundary Positif/Negatif")
    @ValueSource(doubles = {1.0, 0.0, -10.0})
    void testIsValidHarga(double harga) {
        if (harga > 0) {
            assertTrue(ValidationUtils.isValidHarga(harga));
        } else {
            assertFalse(ValidationUtils.isValidHarga(harga));
        }
    }

    @ParameterizedTest
    @DisplayName("Stok/Stok Minimum: Uji Boundary dan Negatif")
    @ValueSource(ints = {0, 1, -1})
    void testIsValidStokAndStokMin(int value) {
        if (value >= 0) {
            assertTrue(ValidationUtils.isValidStok(value));
            assertTrue(ValidationUtils.isValidStokMinimum(value));
        } else {
            assertFalse(ValidationUtils.isValidStok(value));
            assertFalse(ValidationUtils.isValidStokMinimum(value));
        }
    }

    @ParameterizedTest
    @DisplayName("Persentase: Uji Boundary (0, 100) dan Invalid")
    @ValueSource(doubles = {0.0, 100.0, -0.001, 100.001})
    void testIsValidPersentase(double persentase) {
        if (persentase >= 0 && persentase <= 100) {
            assertTrue(ValidationUtils.isValidPersentase(persentase));
        } else {
            assertFalse(ValidationUtils.isValidPersentase(persentase));
        }
    }

    @ParameterizedTest
    @DisplayName("Kuantitas: Uji Boundary (0, 1) dan Invalid")
    @ValueSource(ints = {1, 0, -5})
    void testIsValidKuantitas(int kuantitas) {
        if (kuantitas > 0) {
            assertTrue(ValidationUtils.isValidKuantitas(kuantitas));
        } else {
            assertFalse(ValidationUtils.isValidKuantitas(kuantitas));
        }
    }

    // ----------------------------------------------------
    // 3. Tests untuk isValidProduk (Menguji semua short-circuit)
    // ----------------------------------------------------

    @Test
    @DisplayName("isValidProduk: Produk Valid (Happy Path)")
    void testIsValidProduk_Valid() {
        // Menggunakan kategori yang valid sebagai kode: "ELEC"
        Produk validProduk = new Produk("PROD1", "Laptop Gaming", "ELEC", 15000000, 10, 5);
        assertTrue(ValidationUtils.isValidProduk(validProduk));
    }

    @Test
    @DisplayName("isValidProduk: Gagal jika Produk Null")
    void testIsValidProduk_Null() {
        assertFalse(ValidationUtils.isValidProduk(null)); // Branch produk == null
    }

    // Menguji setiap kondisi '&&' menjadi false untuk memaksa short-circuit:
    @Test
    @DisplayName("isValidProduk: Gagal jika Kode Produk Invalid")
    void testIsValidProduk_InvalidKode() {
        Produk p = new Produk("A", "Laptop Gaming", "ELEC", 15000000, 10, 5);
        assertFalse(ValidationUtils.isValidProduk(p));
    }

    @Test
    @DisplayName("isValidProduk: Gagal jika Nama Produk Invalid")
    void testIsValidProduk_InvalidNama() {
        Produk p = new Produk("PROD1", "A", "ELEC", 15000000, 10, 5);
        assertFalse(ValidationUtils.isValidProduk(p));
    }

    @Test
    @DisplayName("isValidProduk: Gagal jika Kategori Invalid")
    void testIsValidProduk_InvalidKategori() {
        Produk p = new Produk("PROD1", "Laptop Gaming", "E", 15000000, 10, 5);
        assertFalse(ValidationUtils.isValidProduk(p));
    }

    @Test
    @DisplayName("isValidProduk: Gagal jika Harga Invalid")
    void testIsValidProduk_InvalidHarga() {
        Produk p = new Produk("PROD1", "Laptop Gaming", "ELEC", 0.0, 10, 5);
        assertFalse(ValidationUtils.isValidProduk(p));
    }

    @Test
    @DisplayName("isValidProduk: Gagal jika Stok Invalid (< 0)")
    void testIsValidProduk_InvalidStok() {
        Produk p = new Produk("PROD1", "Laptop Gaming", "ELEC", 15000000, -5, 2);
        assertFalse(ValidationUtils.isValidProduk(p));
    }

    @Test
    @DisplayName("isValidProduk: Gagal jika Stok Minimum Invalid (< 0)")
    void testIsValidProduk_InvalidStokMin() {
        Produk p = new Produk("PROD1", "Laptop Gaming", "ELEC", 15000000, 5, -2);
        assertFalse(ValidationUtils.isValidProduk(p));
    }

    // Test untuk mengeksekusi dua validasi terakhir (redundant checks)
    @Test
    @DisplayName("isValidProduk: Redundant checks di akhir ekspresi")
    void testIsValidProduk_RedundantChecks() {
        // Redundant checks akan ter-cover jika semua validasi sebelumnya TRUE,
        // yang sudah terjadi di testIsValidProduk_Valid.
        // Test ini hanya memastikan coverage pada logika stok/stokMinimum >= 0
        Produk p = new Produk("PROD1", "Nama Pjg", "KTG1", 1.0, 1, 1);
        assertTrue(ValidationUtils.isValidProduk(p));
    }


    // ----------------------------------------------------
    // 4. Tests untuk isValidKategori (Menguji semua short-circuit)
    // ----------------------------------------------------

    @Test
    @DisplayName("isValidKategori: Kategori Valid (Happy Path)")
    void testIsValidKategori_Valid() {
        Kategori validKategori = new Kategori("KTG01", "Elektronik", "Deskripsi pendek.");
        assertTrue(ValidationUtils.isValidKategori(validKategori));
    }

    @Test
    @DisplayName("isValidKategori: Gagal jika Kategori Null")
    void testIsValidKategori_Null() {
        assertFalse(ValidationUtils.isValidKategori(null));
    }

    @Test
    @DisplayName("isValidKategori: Gagal jika Kode Kategori Invalid")
    void testIsValidKategori_InvalidKode() {
        Kategori k = new Kategori("K", "Elektronik", "Desc.");
        assertFalse(ValidationUtils.isValidKategori(k));
    }

    @Test
    @DisplayName("isValidKategori: Gagal jika Nama Kategori Invalid")
    void testIsValidKategori_InvalidNama() {
        Kategori k = new Kategori("KTG01", "A", "Desc."); // Nama: "A" (< 3 chars)
        assertFalse(ValidationUtils.isValidKategori(k));
    }

    @Test
    @DisplayName("isValidKategori: Deskripsi Null Valid")
    void testIsValidKategori_NullDeskripsi() {
        Kategori kategori = new Kategori("KTG01", "Elektronik", null);
        assertTrue(ValidationUtils.isValidKategori(kategori)); // Branch deskripsi == null (True)
    }

    @Test
    @DisplayName("isValidKategori: Deskripsi Panjang > 500 Invalid")
    void testIsValidKategori_LongDeskripsi() {
        String longDesc = "x".repeat(501);
        Kategori invalidKategori = new Kategori("KTG01", "Elektronik", longDesc);
        assertFalse(ValidationUtils.isValidKategori(invalidKategori)); // Branch length() <= 500 (False)
    }
}
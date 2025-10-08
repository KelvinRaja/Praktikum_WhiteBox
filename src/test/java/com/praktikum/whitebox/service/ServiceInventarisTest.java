package com.praktikum.whitebox.service;

import com.praktikum.whitebox.model.Produk;
import com.praktikum.whitebox.repository.RepositoryProduk;
import com.praktikum.whitebox.util.ValidationUtils; // Diperlukan untuk validasi

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Test Service Inventaris dengan Mocking")
public class ServiceInventarisTest {

    @Mock
    private RepositoryProduk mockRepositoryProduk;

    @InjectMocks // Inject mockRepositoryProduk ke serviceInventaris
    private ServiceInventaris serviceInventaris;

    // Produk valid yang kode, nama, dan kategorinya valid untuk ValidationUtils
    private Produk produkTest;
    private final String VALID_KODE = "PROD001";
    private final String INVALID_KODE = "A"; // Kode kurang dari 3 char

    @BeforeEach
    void setup() {
        produkTest = new Produk(VALID_KODE, "Laptop Gaming", "ELEC", 15000000, 10, 5);
        // Penting: Diperlukan untuk MockitoExtension, tetapi @ExtendWith(MockitoExtension.class)
        // sudah melakukan injeksi.
    }

    // ----------------------------------------------------
    // 1. tambahProduk (Mencakup semua 3 Branches)
    // ----------------------------------------------------

    @Test
    @DisplayName("Tambah produk berhasil semua kondisi valid")
    void testTambahProdukBerhasil() {
        // Asumsi ValidationUtils.isValidProduk(produkTest) == true
        when(mockRepositoryProduk.cariByKode(VALID_KODE)).thenReturn(Optional.empty());
        when(mockRepositoryProduk.simpan(produkTest)).thenReturn(true);
        assertTrue(serviceInventaris.tambahProduk(produkTest));
        verify(mockRepositoryProduk).simpan(produkTest);
    }

    @Test
    @DisplayName("Tambah produk gagal produk sudah ada")
    void testTambahProdukGagalSudahAda() {
        // Asumsi ValidationUtils.isValidProduk(produkTest) == true
        when(mockRepositoryProduk.cariByKode(VALID_KODE)).thenReturn(Optional.of(produkTest));
        assertFalse(serviceInventaris.tambahProduk(produkTest));
        verify(mockRepositoryProduk, never()).simpan(any(Produk.class));
    }

    // PENTING: Untuk menguji branch "if (!ValidationUtils.isValidProduk(produk))",
    // Anda harus membuat objek Produk yang TIDAK valid (misal, kode terlalu pendek),
    // karena Validasi dijalankan statis dan TIDAK bisa di-mock.
    @Test
    @DisplayName("Tambah produk gagal validasi input")
    void testTambahProdukGagalValidasi() {
        // Produk yang kodenya INVALID menurut ValidationUtils
        Produk produkInvalid = new Produk(INVALID_KODE, "Nama", "ELEC", 100.0, 1, 1);
        assertFalse(serviceInventaris.tambahProduk(produkInvalid));
        verify(mockRepositoryProduk, never()).cariByKode(anyString());
    }

    // ----------------------------------------------------
    // 2. hapusProduk (Mencakup semua 4 Branches)
    // ----------------------------------------------------

    @Test
    @DisplayName("Hapus produk berhasil stok 0")
    void testHapusProdukBerhasil() {
        Produk produkHabis = new Produk(VALID_KODE, "Laptop", "ELEC", 100.0, 0, 1);
        when(mockRepositoryProduk.cariByKode(VALID_KODE)).thenReturn(Optional.of(produkHabis));
        when(mockRepositoryProduk.hapus(VALID_KODE)).thenReturn(true);
        assertTrue(serviceInventaris.hapusProduk(VALID_KODE));
    }

    @Test
    @DisplayName("Hapus produk gagal stok > 0")
    void testHapusProdukGagalStokAda() {
        // Produk dengan stok > 0
        when(mockRepositoryProduk.cariByKode(VALID_KODE)).thenReturn(Optional.of(produkTest));
        assertFalse(serviceInventaris.hapusProduk(VALID_KODE));
        verify(mockRepositoryProduk, never()).hapus(anyString());
    }

    @Test
    @DisplayName("Hapus produk gagal kode tidak valid")
    void testHapusProdukGagalKodeInvalid() {
        assertFalse(serviceInventaris.hapusProduk(INVALID_KODE));
        verify(mockRepositoryProduk, never()).cariByKode(anyString());
    }

    @Test
    @DisplayName("Hapus produk gagal produk tidak ditemukan")
    void testHapusProdukGagalTidakAda() {
        when(mockRepositoryProduk.cariByKode(VALID_KODE)).thenReturn(Optional.empty());
        assertFalse(serviceInventaris.hapusProduk(VALID_KODE));
        verify(mockRepositoryProduk, never()).hapus(anyString());
    }

    // ----------------------------------------------------
    // 3. cariProdukByKode (Mencakup semua 2 Branches)
    // ----------------------------------------------------

    @Test
    @DisplayName("Cari produk by kode gagal kode invalid")
    void testCariByKodeGagalInvalid() {
        assertTrue(serviceInventaris.cariProdukByKode(INVALID_KODE).isEmpty());
        verify(mockRepositoryProduk, never()).cariByKode(anyString());
    }

    // ----------------------------------------------------
    // 4. updateStok (Mencakup semua 3 Branches)
    // ----------------------------------------------------

    @Test
    @DisplayName("Update stok gagal kode invalid atau stok negatif")
    void testUpdateStokGagalInvalid() {
        assertFalse(serviceInventaris.updateStok(INVALID_KODE, 10)); // Kode Invalid
        assertFalse(serviceInventaris.updateStok(VALID_KODE, -1)); // Stok Negatif
        verify(mockRepositoryProduk, never()).cariByKode(anyString());
    }

    @Test
    @DisplayName("Update stok gagal produk tidak ditemukan")
    void testUpdateStokGagalNotFound() {
        when(mockRepositoryProduk.cariByKode(VALID_KODE)).thenReturn(Optional.empty());
        assertFalse(serviceInventaris.updateStok(VALID_KODE, 10));
        verify(mockRepositoryProduk, never()).updateStok(anyString(), anyInt());
    }

    // ----------------------------------------------------
    // 5. keluarStok (Mencakup semua 4 Branches)
    // ----------------------------------------------------

    @Test
    @DisplayName("Keluar stok berhasil stok mencukupi")
    void testKeluarStokBerhasil() {
        when(mockRepositoryProduk.cariByKode(VALID_KODE)).thenReturn(Optional.of(produkTest));
        when(mockRepositoryProduk.updateStok(VALID_KODE, 5)).thenReturn(true);
        assertTrue(serviceInventaris.keluarStok(VALID_KODE, 5));
        verify(mockRepositoryProduk).updateStok(VALID_KODE, 5);
    }

    @Test
    @DisplayName("Keluar stok gagal produk non-aktif")
    void testKeluarStokGagalNonAktif() {
        Produk produkNonAktif = new Produk(VALID_KODE, "Laptop", "ELEC", 100.0, 10, 1);
        produkNonAktif.setAktif(false);
        when(mockRepositoryProduk.cariByKode(VALID_KODE)).thenReturn(Optional.of(produkNonAktif));
        assertFalse(serviceInventaris.keluarStok(VALID_KODE, 5));
        verify(mockRepositoryProduk, never()).updateStok(anyString(), anyInt());
    }

    @Test
    @DisplayName("Keluar stok gagal jumlah > stok")
    void testKeluarStokGagalStokTidakMencukupi() {
        when(mockRepositoryProduk.cariByKode(VALID_KODE)).thenReturn(Optional.of(produkTest));
        assertFalse(serviceInventaris.keluarStok(VALID_KODE, 15)); // Stok hanya 10
        verify(mockRepositoryProduk, never()).updateStok(anyString(), anyInt());
    }

    @Test
    @DisplayName("Keluar stok gagal kode invalid atau jumlah <= 0")
    void testKeluarStokGagalInvalid() {
        assertFalse(serviceInventaris.keluarStok(INVALID_KODE, 5)); // Kode Invalid
        assertFalse(serviceInventaris.keluarStok(VALID_KODE, 0)); // Jumlah nol
        verify(mockRepositoryProduk, never()).cariByKode(anyString());
    }

    // ----------------------------------------------------
    // 6. masukStok (Mencakup semua 3 Branches)
    // ----------------------------------------------------

    @Test
    @DisplayName("Masuk stok berhasil")
    void testMasukStokBerhasil() {
        when(mockRepositoryProduk.cariByKode(VALID_KODE)).thenReturn(Optional.of(produkTest));
        // Stok awal 10 + 5 = 15
        when(mockRepositoryProduk.updateStok(VALID_KODE, 15)).thenReturn(true);
        assertTrue(serviceInventaris.masukStok(VALID_KODE, 5));
    }

    @Test
    @DisplayName("Masuk stok gagal produk non-aktif")
    void testMasukStokGagalNonAktif() {
        Produk produkNonAktif = new Produk(VALID_KODE, "Laptop", "ELEC", 100.0, 10, 1);
        produkNonAktif.setAktif(false);
        when(mockRepositoryProduk.cariByKode(VALID_KODE)).thenReturn(Optional.of(produkNonAktif));
        assertFalse(serviceInventaris.masukStok(VALID_KODE, 5));
        verify(mockRepositoryProduk, never()).updateStok(anyString(), anyInt());
    }

    @Test
    @DisplayName("Masuk stok gagal kode invalid atau jumlah <= 0")
    void testMasukStokGagalInvalid() {
        assertFalse(serviceInventaris.masukStok(INVALID_KODE, 5));
        assertFalse(serviceInventaris.masukStok(VALID_KODE, -5));
        verify(mockRepositoryProduk, never()).cariByKode(anyString());
    }

    // ----------------------------------------------------
    // 7. hitungTotalNilaiInventaris dan hitungTotalStok (Mencakup filter isAktif)
    // ----------------------------------------------------

    @Test
    @DisplayName("Hitung total nilai inventaris (filter non-aktif)")
    void testHitungTotalNilaiInventaris() {
        Produk produk1 = new Produk(VALID_KODE, "Laptop", "ELEC", 100.0, 2, 1);
        Produk produkNonAktif = new Produk("P002", "Keyboard", "ELEC", 30.0, 3, 1);
        produkNonAktif.setAktif(false);

        List<Produk> semuaProduk = Arrays.asList(produk1, produkNonAktif);
        when(mockRepositoryProduk.cariSemua()).thenReturn(semuaProduk);

        // Hanya produk1 yang aktif: (100.0 * 2) = 200.0
        double totalNilai = serviceInventaris.hitungTotalNilaiInventaris();
        assertEquals(200.0, totalNilai, 0.001);
        verify(mockRepositoryProduk).cariSemua();
    }

    @Test
    @DisplayName("Hitung total stok (filter non-aktif)")
    void testHitungTotalStok() {
        Produk produk1 = new Produk(VALID_KODE, "Laptop", "ELEC", 100.0, 2, 1);
        Produk produkNonAktif = new Produk("P002", "Keyboard", "ELEC", 30.0, 3, 1);
        produkNonAktif.setAktif(false);

        List<Produk> semuaProduk = Arrays.asList(produk1, produkNonAktif);
        when(mockRepositoryProduk.cariSemua()).thenReturn(semuaProduk);

        // Hanya produk1 yang aktif: 2
        int totalStok = serviceInventaris.hitungTotalStok();
        assertEquals(2, totalStok);
        verify(mockRepositoryProduk).cariSemua();
    }

    // ----------------------------------------------------
    // 8. Metode Repositori Sederhana
    // ----------------------------------------------------

    @Test
    @DisplayName("Cari produk by nama, kategori, stok menipis, stok habis")
    void testCariSimpleMethods() {
        // Test untuk cariProdukByNama
        serviceInventaris.cariProdukByNama("Laptop");
        verify(mockRepositoryProduk).cariByNama("Laptop");

        // Test untuk cariProdukByKategori
        serviceInventaris.cariProdukByKategori("ELEC");
        verify(mockRepositoryProduk).cariByKategori("ELEC");

        // Test untuk getProdukStokMenipis
        serviceInventaris.getProdukStokMenipis();
        verify(mockRepositoryProduk).cariProdukStokMenipis();

        // Test untuk getProdukStokHabis
        serviceInventaris.getProdukStokHabis();
        verify(mockRepositoryProduk).cariProdukStokHabis();
    }
}
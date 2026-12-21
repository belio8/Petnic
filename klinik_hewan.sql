-- =====================================================================
-- Database  : klinik_hewan
-- Sumber    : ERD-FINAL (notasi Chen) - Sistem Informasi Klinik Hewan
-- DBMS      : MySQL 8.0+ (InnoDB, utf8mb4)
-- Catatan   : Nama kolom FK mengikuti ERD (mis. hewan.id_user = pemilik,
--             rekam_medis.id_user = dokter). Antrean digabung ke tabel
--             pemeriksaan (nomor_antrean, prioritas) sesuai ERD final.
-- =====================================================================

DROP DATABASE IF EXISTS klinik_hewan;
CREATE DATABASE klinik_hewan
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE klinik_hewan;

-- ---------------------------------------------------------------------
-- 1. PENGGUNA (ISA: USERS -> OWNER, DOKTER, ADMIN)
-- ---------------------------------------------------------------------
CREATE TABLE users (
  id_user     INT UNSIGNED NOT NULL AUTO_INCREMENT,
  username    VARCHAR(50)  NOT NULL,
  password    VARCHAR(255) NOT NULL COMMENT 'simpan hash, bukan teks asli',
  nama        VARCHAR(100) NOT NULL,
  no_telepon  VARCHAR(20)  NULL,
  role        ENUM('OWNER','DOKTER','ADMIN') NOT NULL,
  PRIMARY KEY (id_user),
  UNIQUE KEY uq_users_username (username)
) ENGINE=InnoDB;

CREATE TABLE owner (
  id_user  INT UNSIGNED NOT NULL,
  alamat   VARCHAR(255) NULL,
  PRIMARY KEY (id_user),
  CONSTRAINT fk_owner_users FOREIGN KEY (id_user)
    REFERENCES users (id_user) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE dokter (
  id_user  INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_user),
  CONSTRAINT fk_dokter_users FOREIGN KEY (id_user)
    REFERENCES users (id_user) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE admin (
  id_user  INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_user),
  CONSTRAINT fk_admin_users FOREIGN KEY (id_user)
    REFERENCES users (id_user) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. HEWAN (ISA: HEWAN -> CANINE, FELINE, EXOTIC_PET)
-- ---------------------------------------------------------------------
CREATE TABLE hewan (
  id_hewan    INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_user     INT UNSIGNED NOT NULL COMMENT 'pemilik hewan (FK ke owner)',
  nama        VARCHAR(100) NOT NULL,
  berat_badan DECIMAL(6,2) NOT NULL COMMENT 'berat terbaru (kg)',
  jenis       ENUM('CANINE','FELINE','EXOTIC') NOT NULL,
  PRIMARY KEY (id_hewan),
  KEY idx_hewan_owner (id_user),
  CONSTRAINT fk_hewan_owner FOREIGN KEY (id_user)
    REFERENCES owner (id_user) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_hewan_berat CHECK (berat_badan > 0)
) ENGINE=InnoDB;

CREATE TABLE canine (
  id_hewan   INT UNSIGNED NOT NULL,
  ras_anjing VARCHAR(100) NULL,
  PRIMARY KEY (id_hewan),
  CONSTRAINT fk_canine_hewan FOREIGN KEY (id_hewan)
    REFERENCES hewan (id_hewan) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE feline (
  id_hewan   INT UNSIGNED NOT NULL,
  ras_kucing VARCHAR(100) NULL,
  PRIMARY KEY (id_hewan),
  CONSTRAINT fk_feline_hewan FOREIGN KEY (id_hewan)
    REFERENCES hewan (id_hewan) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE exotic_pet (
  id_hewan       INT UNSIGNED NOT NULL,
  jenis_habitat  VARCHAR(100) NULL,
  PRIMARY KEY (id_hewan),
  CONSTRAINT fk_exotic_hewan FOREIGN KEY (id_hewan)
    REFERENCES hewan (id_hewan) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3. KATALOG OBAT DAN PERAWATAN
-- ---------------------------------------------------------------------
CREATE TABLE obat (
  id_obat    INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nama_obat  VARCHAR(100) NOT NULL,
  harga      DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id_obat),
  CONSTRAINT ck_obat_harga CHECK (harga >= 0)
) ENGINE=InnoDB;

CREATE TABLE perawatan (
  id_perawatan    INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nama_perawatan  VARCHAR(100) NOT NULL,
  harga           DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id_perawatan),
  CONSTRAINT ck_perawatan_harga CHECK (harga >= 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 4. PEMERIKSAAN (antrean digabung: nomor_antrean + prioritas)
-- ---------------------------------------------------------------------
CREATE TABLE pemeriksaan (
  id_pemeriksaan  INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_hewan        INT UNSIGNED NOT NULL,
  tanggal         DATETIME NOT NULL COMMENT 'waktu mendaftar',
  tgl_antrean     DATE AS (DATE(tanggal)) STORED COMMENT 'untuk nomor antrean harian',
  keluhan_lain    TEXT NULL,
  berat_badan     DECIMAL(6,2) NOT NULL COMMENT 'berat saat datang (kg)',
  status          ENUM('TERDAFTAR','MENUNGGU','DIPERIKSA','SELESAI')
                  NOT NULL DEFAULT 'TERDAFTAR',
  nomor_antrean   INT UNSIGNED NULL COMMENT 'terisi saat check-in, reset harian',
  prioritas       ENUM('DARURAT','SEDANG','BIASA') NULL
                  COMMENT 'ditentukan otomatis dari gejala',
  PRIMARY KEY (id_pemeriksaan),
  UNIQUE KEY uq_antrean_harian (tgl_antrean, nomor_antrean),
  KEY idx_pemeriksaan_hewan (id_hewan),
  KEY idx_pemeriksaan_status (status, prioritas, nomor_antrean),
  CONSTRAINT fk_pemeriksaan_hewan FOREIGN KEY (id_hewan)
    REFERENCES hewan (id_hewan) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_pemeriksaan_berat CHECK (berat_badan > 0)
) ENGINE=InnoDB;

-- Atribut berganda "gejala"
CREATE TABLE pemeriksaan_gejala (
  id_pemeriksaan  INT UNSIGNED NOT NULL,
  gejala          ENUM('SESAK_NAPAS','BERDARAH_BANYAK','KEJANG',
                       'TIDAK_MAU_MAKAN','MUNTAH_DIARE',
                       'VAKSINASI','KONTROL_RUTIN') NOT NULL,
  PRIMARY KEY (id_pemeriksaan, gejala),
  CONSTRAINT fk_gejala_pemeriksaan FOREIGN KEY (id_pemeriksaan)
    REFERENCES pemeriksaan (id_pemeriksaan) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Relasi M:N "Memilih" (pemeriksaan - perawatan)
CREATE TABLE pemeriksaan_perawatan (
  id_pemeriksaan  INT UNSIGNED NOT NULL,
  id_perawatan    INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_pemeriksaan, id_perawatan),
  KEY idx_pp_perawatan (id_perawatan),
  CONSTRAINT fk_pp_pemeriksaan FOREIGN KEY (id_pemeriksaan)
    REFERENCES pemeriksaan (id_pemeriksaan) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_pp_perawatan FOREIGN KEY (id_perawatan)
    REFERENCES perawatan (id_perawatan) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 5. REKAM MEDIS dan RESEP OBAT
-- ---------------------------------------------------------------------
CREATE TABLE rekam_medis (
  id_rekam_medis     INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_pemeriksaan     INT UNSIGNED NOT NULL,
  id_user            INT UNSIGNED NOT NULL COMMENT 'dokter yang menulis (FK ke dokter)',
  hasil_pemeriksaan  TEXT NULL,
  diagnosis          TEXT NULL,
  tindakan           TEXT NULL,
  PRIMARY KEY (id_rekam_medis),
  UNIQUE KEY uq_rekam_pemeriksaan (id_pemeriksaan),
  KEY idx_rekam_dokter (id_user),
  CONSTRAINT fk_rekam_pemeriksaan FOREIGN KEY (id_pemeriksaan)
    REFERENCES pemeriksaan (id_pemeriksaan) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_rekam_dokter FOREIGN KEY (id_user)
    REFERENCES dokter (id_user) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Relasi M:N "Meresepkan" (rekam_medis - obat) dengan atribut jumlah
CREATE TABLE resep_obat (
  id_rekam_medis  INT UNSIGNED NOT NULL,
  id_obat         INT UNSIGNED NOT NULL,
  jumlah          INT UNSIGNED NOT NULL,
  PRIMARY KEY (id_rekam_medis, id_obat),
  KEY idx_resep_obat (id_obat),
  CONSTRAINT fk_resep_rekam FOREIGN KEY (id_rekam_medis)
    REFERENCES rekam_medis (id_rekam_medis) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_resep_obat FOREIGN KEY (id_obat)
    REFERENCES obat (id_obat) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_resep_jumlah CHECK (jumlah > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 6. PEMBAYARAN
-- ---------------------------------------------------------------------
CREATE TABLE pembayaran (
  id_pembayaran   INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_pemeriksaan  INT UNSIGNED NOT NULL,
  total_biaya     DECIMAL(12,2) NOT NULL DEFAULT 0,
  metode_bayar    VARCHAR(30) NULL,
  tanggal_bayar   DATE NULL,
  status_lunas    TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id_pembayaran),
  UNIQUE KEY uq_bayar_pemeriksaan (id_pemeriksaan),
  CONSTRAINT fk_bayar_pemeriksaan FOREIGN KEY (id_pemeriksaan)
    REFERENCES pemeriksaan (id_pemeriksaan) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_bayar_total CHECK (total_biaya >= 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 7. VIEW BANTU
-- ---------------------------------------------------------------------
-- Daftar antrean untuk dokter/admin: DARURAT -> SEDANG -> BIASA -> nomor
CREATE OR REPLACE VIEW v_antrean AS
SELECT p.id_pemeriksaan, p.tanggal, p.nomor_antrean, p.prioritas, p.status,
       h.id_hewan, h.nama AS nama_hewan, h.jenis,
       u.nama AS nama_owner, p.keluhan_lain
FROM pemeriksaan p
JOIN hewan h  ON h.id_hewan = p.id_hewan
JOIN users u  ON u.id_user  = h.id_user
WHERE p.status = 'MENUNGGU'
ORDER BY DATE(p.tanggal),
         FIELD(p.prioritas,'DARURAT','SEDANG','BIASA'),
         p.nomor_antrean;

-- Total biaya per pemeriksaan = jumlah (harga obat x jumlah) + jumlah harga perawatan
CREATE OR REPLACE VIEW v_total_biaya AS
SELECT p.id_pemeriksaan,
       COALESCE(o.biaya_obat, 0)      AS biaya_obat,
       COALESCE(r.biaya_perawatan, 0) AS biaya_perawatan,
       COALESCE(o.biaya_obat, 0) + COALESCE(r.biaya_perawatan, 0) AS total_biaya
FROM pemeriksaan p
LEFT JOIN (
  SELECT rm.id_pemeriksaan, SUM(ob.harga * ro.jumlah) AS biaya_obat
  FROM rekam_medis rm
  JOIN resep_obat ro ON ro.id_rekam_medis = rm.id_rekam_medis
  JOIN obat ob       ON ob.id_obat = ro.id_obat
  GROUP BY rm.id_pemeriksaan
) o ON o.id_pemeriksaan = p.id_pemeriksaan
LEFT JOIN (
  SELECT pp.id_pemeriksaan, SUM(pr.harga) AS biaya_perawatan
  FROM pemeriksaan_perawatan pp
  JOIN perawatan pr ON pr.id_perawatan = pp.id_perawatan
  GROUP BY pp.id_pemeriksaan
) r ON r.id_pemeriksaan = p.id_pemeriksaan;

-- Laporan pemasukan per tanggal
CREATE OR REPLACE VIEW v_laporan_pemasukan AS
SELECT tanggal_bayar, COUNT(*) AS jumlah_transaksi, SUM(total_biaya) AS total_pemasukan
FROM pembayaran
WHERE status_lunas = 1
GROUP BY tanggal_bayar;

-- ---------------------------------------------------------------------
-- 8. DATA AWAL (contoh, hapus bila tidak diperlukan)
-- ---------------------------------------------------------------------
-- Password di-hash SHA-256 (SHA2(...,256)), sama dengan PasswordUtil.hash()
INSERT INTO users (username, password, nama, no_telepon, role) VALUES
  ('admin',  SHA2('admin123', 256),  'Administrator', '081200000001', 'ADMIN'),
  ('dokter1',SHA2('dokter123', 256), 'drh. Contoh',   '081200000002', 'DOKTER'),
  ('owner1', SHA2('owner123', 256),  'Owner Contoh',  '081200000003', 'OWNER');

INSERT INTO admin  (id_user) SELECT id_user FROM users WHERE username = 'admin';
INSERT INTO dokter (id_user) SELECT id_user FROM users WHERE username = 'dokter1';
INSERT INTO owner  (id_user, alamat)
  SELECT id_user, 'Jl. Contoh No. 1' FROM users WHERE username = 'owner1';

INSERT INTO obat (nama_obat, harga) VALUES
  ('Vaksin Rabies', 150000),
  ('Antibiotik', 50000),
  ('Vitamin', 30000);

INSERT INTO perawatan (nama_perawatan, harga) VALUES
  ('Grooming', 100000),
  ('Potong Kuku', 25000);
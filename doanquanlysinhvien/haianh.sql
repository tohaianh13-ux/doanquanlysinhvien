IF DB_ID(N'doanqlsinhvien') IS NULL
BEGIN
    CREATE DATABASE doanqlsinhvien;
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'quanlysv_user')
BEGIN
    CREATE LOGIN quanlysv_user WITH PASSWORD = '123456';
END
GO
USE doanqlsinhvien;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'quanlysv_user')
BEGIN
    CREATE USER quanlysv_user FOR LOGIN quanlysv_user;
END
GO

ALTER ROLE db_owner ADD MEMBER quanlysv_user;
GO


CREATE TABLE khoa (
    ma_khoa VARCHAR(20) PRIMARY KEY,
    ten_khoa NVARCHAR(100) NOT NULL
);
GO

CREATE TABLE lop (
    ma_lop VARCHAR(20) PRIMARY KEY,
    ten_lop NVARCHAR(100) NOT NULL,
    ma_khoa VARCHAR(20) NOT NULL,
    CONSTRAINT FK_lop_khoa FOREIGN KEY (ma_khoa) REFERENCES khoa(ma_khoa)
);
GO

CREATE TABLE sinh_vien (
    ma_sv VARCHAR(20) PRIMARY KEY,
    ho_ten NVARCHAR(100) NOT NULL,
    gioi_tinh NVARCHAR(10) NOT NULL,
    ngay_sinh DATE NOT NULL,
    dia_chi NVARCHAR(255),
    email VARCHAR(100) NOT NULL UNIQUE,
    so_dien_thoai VARCHAR(15),
    ma_lop VARCHAR(20) NOT NULL,
    CONSTRAINT FK_sinh_vien_lop FOREIGN KEY (ma_lop) REFERENCES lop(ma_lop)
);
GO

CREATE TABLE mon_hoc (
    ma_mh VARCHAR(20) PRIMARY KEY,
    ten_mh NVARCHAR(100) NOT NULL,
    so_tin_chi INT NOT NULL CHECK (so_tin_chi > 0 AND so_tin_chi <= 15),
    ma_khoa VARCHAR(20) NOT NULL,
    CONSTRAINT FK_mon_hoc_khoa FOREIGN KEY (ma_khoa) REFERENCES khoa(ma_khoa)
);
GO

CREATE TABLE ket_qua (
    id INT IDENTITY(1,1) PRIMARY KEY,
    ma_sv VARCHAR(20) NOT NULL,
    ma_mh VARCHAR(20) NOT NULL,
    hoc_ky VARCHAR(20) NOT NULL,
    diem_qua_trinh FLOAT NOT NULL CHECK (diem_qua_trinh >= 0 AND diem_qua_trinh <= 10),
    diem_thi FLOAT NOT NULL CHECK (diem_thi >= 0 AND diem_thi <= 10),
    diem_tong_ket FLOAT NOT NULL CHECK (diem_tong_ket >= 0 AND diem_tong_ket <= 10),
    diem_chu VARCHAR(5) NOT NULL,
    ket_qua NVARCHAR(20) NOT NULL,
    CONSTRAINT UQ_ket_qua_sv_mh_hk UNIQUE (ma_sv, ma_mh, hoc_ky),
    CONSTRAINT FK_ket_qua_sv FOREIGN KEY (ma_sv) REFERENCES sinh_vien(ma_sv),
    CONSTRAINT FK_ket_qua_mh FOREIGN KEY (ma_mh) REFERENCES mon_hoc(ma_mh)
);
GO

CREATE TABLE tai_khoan (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(64) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'USER'))
);
GO


CREATE VIEW vw_ThongKeGPA AS
SELECT
    sv.ma_sv,
    sv.ho_ten,
    sv.ma_lop,
    ISNULL(SUM(mh.so_tin_chi), 0) AS tong_tin_chi,
    CAST(ROUND(ISNULL(SUM(kq.diem_tong_ket * mh.so_tin_chi) / NULLIF(SUM(mh.so_tin_chi), 0), 0), 2) AS DECIMAL(4,2)) AS gpa_he_10,
    CAST(ROUND(ISNULL(SUM(
        CASE kq.diem_chu
            WHEN 'A' THEN 4.0
            WHEN 'B' THEN 3.0
            WHEN 'C' THEN 2.0
            WHEN 'D' THEN 1.0
            ELSE 0.0
        END * mh.so_tin_chi
    ) / NULLIF(SUM(mh.so_tin_chi), 0), 0), 2) AS DECIMAL(4,2)) AS gpa_he_4
FROM sinh_vien sv
LEFT JOIN ket_qua kq ON sv.ma_sv = kq.ma_sv
LEFT JOIN mon_hoc mh ON kq.ma_mh = mh.ma_mh
GROUP BY sv.ma_sv, sv.ho_ten, sv.ma_lop;
GO

CREATE PROCEDURE sp_ThongKeSiSoLop
AS
BEGIN
    SET NOCOUNT ON;
    SELECT
        l.ma_lop,
        l.ten_lop,
        l.ma_khoa,
        COUNT(sv.ma_sv) AS si_so
    FROM lop l
    LEFT JOIN sinh_vien sv ON l.ma_lop = sv.ma_lop
    GROUP BY l.ma_lop, l.ten_lop, l.ma_khoa
    ORDER BY l.ma_lop;
END
GO

INSERT INTO tai_khoan (username, password, role) VALUES
('admin', LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', '123456'), 2)), 'ADMIN'),
('user',  LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', '123456'), 2)), 'USER');
GO

INSERT INTO khoa (ma_khoa, ten_khoa) VALUES
('CNTT', N'Công nghệ thông tin'),
('KT', N'Kinh tế'),
('YK', N'Y Khoa');
GO

INSERT INTO lop (ma_lop, ten_lop, ma_khoa) VALUES
('CNTT01', N'Công nghệ thông tin 01', 'CNTT'),
('CNTT02', N'Công nghệ thông tin 02', 'CNTT'),
('KT01', N'Quản trị kinh doanh 01', 'KT'),
('YK01', N'Y đa khoa 01', 'YK');
GO

INSERT INTO sinh_vien (ma_sv, ho_ten, gioi_tinh, ngay_sinh, dia_chi, email, so_dien_thoai, ma_lop) VALUES
('SV001', N'Nguyễn Văn An', N'Nam', '2005-03-15', N'Hà Nội', 'an.nv@gmail.com', '0912345678', 'CNTT01'),
('SV002', N'Trần Thị Bình', N'Nữ', '2005-07-20', N'Hải Phòng', 'binh.tt@gmail.com', '0987654321', 'CNTT01'),
('SV003', N'Lê Minh Cường', N'Nam', '2005-11-05', N'Hưng Yên', 'cuong.lm@gmail.com', '0901122334', 'CNTT02'),
('SV004', N'Phạm Thu Dung', N'Nữ', '2005-01-28', N'Nam Định', 'dung.pt@gmail.com', '0933445566', 'KT01'),
('SV005', N'Hoàng Gia Huy', N'Nam', '2005-09-12', N'Bắc Ninh', 'huy.hg@gmail.com', '0977889900', 'YK01');
GO

INSERT INTO mon_hoc (ma_mh, ten_mh, so_tin_chi, ma_khoa) VALUES
('JAVA01', N'Lập trình Java', 3, 'CNTT'),
('CSDL01', N'Cơ sở dữ liệu', 3, 'CNTT'),
('KTVM01', N'Kinh tế vi mô', 2, 'KT'),
('GPH01', N'Giải phẫu học', 4, 'YK');
GO

INSERT INTO ket_qua (ma_sv, ma_mh, hoc_ky, diem_qua_trinh, diem_thi, diem_tong_ket, diem_chu, ket_qua) VALUES
('SV001', 'JAVA01', 'HK1-2025', 8.5, 9.0, 8.8, 'A', N'Đạt'),
('SV001', 'CSDL01', 'HK1-2025', 8.0, 8.8, 8.5, 'A', N'Đạt'),
('SV002', 'JAVA01', 'HK1-2025', 7.0, 7.5, 7.3, 'B', N'Đạt'),
('SV003', 'CSDL01', 'HK1-2025', 3.5, 3.0, 3.2, 'F', N'Không đạt'),
('SV004', 'KTVM01', 'HK1-2025', 6.0, 5.5, 5.7, 'C', N'Đạt');
GO
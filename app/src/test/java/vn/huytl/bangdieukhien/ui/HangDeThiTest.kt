package vn.huytl.bangdieukhien.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.huytl.bangdieukhien.data.DeThiTT
import java.util.Calendar

/**
 * Cac hang "Đề thi thử <môn>" o tab Gio choi (1/10/2026): thu tu hang theo mon, tieu de, dong
 * tom tat, chu tinh trang tung de trong danh sach "Xem đề", cau hoi lai truoc khi mo.
 */
class HangDeThiTest {

    private val con = "Lê Hòa"

    private fun de(
        ma: String,
        tt: String,
        mon: String = "Toán",
        phamVi: String = "",
        thieu: String = "",
        sao: Int = -1,
        toiDa: Int = -1,
        nopLuc: Long = 0L,
        doRong: Int = -1,
        lop: Int = DeThiTT.LOP_8,
        ten: String = "Đề $ma",
        daDong: Boolean = false
    ) = DeThiTT(
        ma = ma, ten = ten, tt = tt, mon = mon, phamVi = phamVi, thieu = thieu,
        sao = sao, toiDa = toiDa, nopLuc = nopLuc, doRong = doRong, lop = lop, daDong = daDong
    )

    @Test
    fun hang_xep_toan_khtn_tieng_anh_roi_toi_mon_la() {
        val ds = listOf(
            de("GK1-1", DeThiTT.SAN, mon = "Tiếng Anh"),
            de("TH-1", DeThiTT.SAN, mon = "Tin học"),
            de("KGK1-1", DeThiTT.KHOA, mon = "Khoa học tự nhiên"),
            de("TGK1-1", DeThiTT.XONG, mon = "Toán"),
            de("GK1-2", DeThiTT.KHOA, mon = "Tiếng Anh"),
            de("LS-1", DeThiTT.SAN, mon = "Lịch sử")
        )

        val hang = HangDeThi.theoMon(ds)

        // Mon la xep sau ba mon chinh, theo thu tu gap trong danh sach tablet gui.
        assertEquals(
            listOf("Toán", "Khoa học tự nhiên", "Tiếng Anh", "Tin học", "Lịch sử"),
            hang.map { it.mon }
        )
        // Trong mot hang, de giu thu tu tablet gui.
        assertEquals(listOf("GK1-1", "GK1-2"), hang[2].cac.map { it.ma })
    }

    @Test
    fun mon_khong_co_de_thi_khong_co_hang() {
        val hang = HangDeThi.theoMon(listOf(de("GK1-1", DeThiTT.SAN, mon = "Tiếng Anh")))
        assertEquals(listOf("Tiếng Anh"), hang.map { it.mon })
        assertEquals(emptyList<HangDeThi.Mon>(), HangDeThi.theoMon(emptyList()))
    }

    @Test
    fun tieu_de_hang_viet_tat_khtn() {
        assertEquals("Đề thi thử Toán", HangDeThi.tieuDe("Toán"))
        assertEquals("Đề thi thử KHTN", HangDeThi.tieuDe("Khoa học tự nhiên"))
        assertEquals("Đề thi thử Tiếng Anh", HangDeThi.tieuDe("Tiếng Anh"))
        assertEquals("Đề thi thử Tin học", HangDeThi.tieuDe("Tin học"))
        assertEquals("Đề thi thử", HangDeThi.tieuDe(""))
    }

    /**
     * Tu 8/12/2026 de dang mo moi de mot dong rieng tren the ([HangDeThi.cacDangMo]), dong tom tat
     * chi con so de da lam. Truoc do dong nay chi ghi mot de dang mo, de mo them khong hien.
     */
    @Test
    fun tom_tat_chi_con_so_de_da_lam_de_dang_mo_tach_dong_rieng() {
        val khoa = de("TCK1-1", DeThiTT.KHOA, phamVi = "Đại số tới Bài 18", thieu = "Đại số mới tới Bài 9, đề cần Bài 18")
        val ds = listOf(
            de("TGK1-1", DeThiTT.XONG, sao = 30, toiDa = 40), de("TGK1-2", DeThiTT.DANG),
            de("TGK1-3", DeThiTT.SAN), de("TGK1-4", DeThiTT.MO), de("TCK1-2", DeThiTT.MO), khoa
        )

        assertEquals("Đã làm 1/6 đề", HangDeThi.tomTat(ds))
        assertEquals("ca ba de dang mo, theo thu tu tablet gui", listOf("TGK1-2", "TGK1-4", "TCK1-2"), HangDeThi.cacDangMo(ds).map { it.ma })
        assertEquals("Đã làm 0/2 đề", HangDeThi.tomTat(listOf(de("TGK1-2", DeThiTT.MO), khoa)))
        // Con de mo duoc, hay da lam mot de: van dem so de nhu truoc, khong noi "Mở khi".
        assertEquals("Đã làm 0/2 đề", HangDeThi.tomTat(listOf(de("TGK1-2", DeThiTT.SAN), khoa)))
        assertEquals(
            "Đã làm 1/2 đề",
            HangDeThi.tomTat(listOf(de("TGK1-1", DeThiTT.XONG, sao = 30, toiDa = 40), khoa))
        )
    }

    /** Moi de deu khoa, chua lam de nao: noi de hep nhat (theo doRong tablet gui) se mo khi nao. */
    @Test
    fun chua_mo_duoc_chua_lam_de_nao_thi_noi_de_hep_nhat_mo_khi_nao() {
        val ds = listOf(
            de(
                "TCK1-1", DeThiTT.KHOA, phamVi = "Đại số tới Bài 20, Hình học tới Bài 17",
                thieu = "Đại số mới tới Bài 9, đề cần Bài 20; Hình học mới tới Bài 12, đề cần Bài 17", doRong = 20
            ),
            de(
                "TGK1-2", DeThiTT.KHOA, phamVi = "Đại số tới Bài 9, Hình học tới Bài 14",
                thieu = "Hình học mới tới Bài 12, đề cần Bài 14", doRong = 14
            ),
            // Cung do rong voi de tren: lay de dung truoc trong bo de.
            de(
                "TGK1-3", DeThiTT.KHOA, phamVi = "Đại số tới Bài 9, Hình học tới Bài 13",
                thieu = "Đại số mới tới Bài 5, đề cần Bài 9", doRong = 14
            )
        )

        assertEquals("Mở khi lớp học Đại số tới Bài 9, Hình học tới Bài 14", HangDeThi.tomTat(ds))
    }

    /** Dong tom tat ghi nguyen chu pham vi, khong tach chu phan thieu (tablet doi cach viet cung khong hong). */
    @Test
    fun mo_khi_ghi_nguyen_chu_pham_vi_khong_biet_do_rong_thi_theo_thu_tu_gui() {
        val khtn = de(
            "KGK1-1", DeThiTT.KHOA, mon = "Khoa học tự nhiên", phamVi = "Hoá tới Bài 6, Sinh tới Bài 31",
            thieu = "Sinh chưa chọn bài, đề cần Bài 31"
        )
        assertEquals("Mở khi lớp học Hoá tới Bài 6, Sinh tới Bài 31", HangDeThi.tomTat(listOf(khtn)))

        val khongBiet = listOf(
            de("TGK1-1", DeThiTT.KHOA, phamVi = "Đại số tới Bài 9"),
            de("TGK1-2", DeThiTT.KHOA, phamVi = "Đại số tới Bài 5", doRong = 5)
        )
        assertEquals("de biet do rong dung truoc de khong biet", "Mở khi lớp học Đại số tới Bài 5", HangDeThi.tomTat(khongBiet))
        assertEquals(
            "Mở khi lớp học Đại số tới Bài 9",
            HangDeThi.tomTat(listOf(de("TGK1-1", DeThiTT.KHOA, phamVi = "Đại số tới Bài 9"), de("TGK1-3", DeThiTT.KHOA, phamVi = "Đại số tới Bài 2")))
        )
    }

    @Test
    fun tablet_ban_cu_khong_gui_phan_thieu_thi_noi_theo_pham_vi() {
        val ds = DeThiTT.doc(
            null,
            listOf(
                mapOf("ma" to "GK1-4", "ten" to "Đề giữa kì 1 số 4", "den" to 9L, "tt" to "KHOA"),
                mapOf("ma" to "GK1-1", "ten" to "Đề giữa kì 1 số 1", "den" to 3L, "tt" to "KHOA")
            )
        )!!
        assertEquals("Mở khi lớp học tới Unit 3", HangDeThi.tomTat(ds))

        // Khong co ca pham vi lan phan thieu: khong co gi de noi, dem so de nhu cu.
        assertEquals("Đã làm 0/1 đề", HangDeThi.tomTat(listOf(de("X-1", DeThiTT.KHOA))))
    }

    @Test
    fun nhan_tinh_trang_tung_loai() {
        assertEquals("Chưa tới", HangDeThi.nhan(de("A", DeThiTT.KHOA)))
        assertEquals("Mở được", HangDeThi.nhan(de("A", DeThiTT.SAN)))
        assertEquals("Đang mở", HangDeThi.nhan(de("A", DeThiTT.MO)))
        assertEquals("Đang làm", HangDeThi.nhan(de("A", DeThiTT.DANG)))
        assertEquals("Đã làm 41/55 ★", HangDeThi.nhan(de("A", DeThiTT.XONG, sao = 41, toiDa = 55)))
        assertEquals("Đã làm", HangDeThi.nhan(de("A", DeThiTT.XONG)))
        // Tinh trang la thi hien nguyen ten loai, khong de nhan trong.
        assertEquals("Het", HangDeThi.nhan(de("A", "HET")))
    }

    @Test
    fun dong_phu_noi_phan_thieu_ngay_nop_va_de_da_dong() {
        // Lay ms theo gio may chay test, de ngay in ra khong phu thuoc mui gio.
        val luc = Calendar.getInstance().apply { set(2026, Calendar.SEPTEMBER, 28, 20, 15, 0) }.timeInMillis

        assertEquals("thiếu Bài 15–17", HangDeThi.dongPhu(de("A", DeThiTT.KHOA, phamVi = "Bài 1–17", thieu = "thiếu Bài 15–17"), con))
        assertEquals("tablet ban cu: noi theo pham vi", "cần học tới Unit 3", HangDeThi.dongPhu(de("A", DeThiTT.KHOA, phamVi = "tới Unit 3"), con))
        assertEquals("", HangDeThi.dongPhu(de("A", DeThiTT.KHOA), con))
        assertEquals("nộp 28/09", HangDeThi.dongPhu(de("A", DeThiTT.XONG, sao = 41, toiDa = 55, nopLuc = luc), con))
        assertEquals("", HangDeThi.dongPhu(de("A", DeThiTT.XONG, sao = 41, toiDa = 55), con))
        assertEquals("Lê Hòa chưa bắt đầu", HangDeThi.dongPhu(de("A", DeThiTT.MO), con))
        assertEquals("", HangDeThi.dongPhu(de("A", DeThiTT.DANG), con))
        assertEquals(
            "Ba Huy đã đóng, tablet không tự mở lại",
            HangDeThi.dongPhu(de("A", DeThiTT.SAN, daDong = true), con)
        )
        assertEquals(
            "thiếu Bài 15–17, Ba Huy đã đóng, tablet không tự mở lại",
            HangDeThi.dongPhu(de("A", DeThiTT.KHOA, thieu = "thiếu Bài 15–17", daDong = true), con)
        )
    }

    /** Hop "Xem đề" chia theo ky doc tu ma de (8/12/2026), thu tu ky trong nam hoc. */
    @Test
    fun nhom_theo_ky_doc_tu_ma_de() {
        val ds = listOf(
            de("TV10-1", DeThiTT.KHOA, lop = DeThiTT.LOP_9),
            de("TCK1-1", DeThiTT.SAN),
            de("TGK1-1", DeThiTT.XONG, sao = 20, toiDa = 30),
            de("TCK1-DC1", DeThiTT.KHOA),
            de("T9GK1-KS1", DeThiTT.KHOA),
            de("GK2-3", DeThiTT.KHOA, mon = "Tiếng Anh"),
            de("TCK2-1", DeThiTT.KHOA),
            de("LA-1", DeThiTT.SAN)
        )
        val nhom = HangDeThi.nhomTheoKy(ds)
        assertEquals(listOf("Giữa kỳ I", "Cuối kỳ I", "Giữa kỳ II", "Cuối kỳ II", "Vào lớp 10", "Đề khác"), nhom.map { it.ten })
        assertEquals("de khao sat nam trong giua ky I", listOf("TGK1-1", "T9GK1-KS1"), nhom[0].cac.map { it.ma })
        assertEquals("de cuong nam trong ky cua ma, giu thu tu gui", listOf("TCK1-1", "TCK1-DC1"), nhom[1].cac.map { it.ma })
        assertEquals("ma khong doc ra ky khong bi mat", listOf("LA-1"), nhom[5].cac.map { it.ma })
        assertEquals(ds.size, nhom.sumOf { it.cac.size })

        assertEquals(listOf("Giữa kỳ I"), HangDeThi.nhomTheoKy(listOf(de("TGK1-1", DeThiTT.SAN))).map { it.ten })
    }

    @Test
    fun nhom_con_de_mo_duoc_thi_mo_san_dem_so_de_da_lam() {
        fun n(vararg cac: DeThiTT) = HangDeThi.Nhom("GK1", "Giữa kỳ I", cac.toList())
        assertTrue(HangDeThi.moSan(n(de("A", DeThiTT.XONG, sao = 1, toiDa = 2), de("B", DeThiTT.SAN))))
        assertTrue(HangDeThi.moSan(n(de("A", DeThiTT.KHOA), de("B", DeThiTT.MO))))
        assertTrue(HangDeThi.moSan(n(de("A", DeThiTT.DANG))))
        assertFalse("toan de chua toi thi thu gon", HangDeThi.moSan(n(de("A", DeThiTT.KHOA), de("B", DeThiTT.KHOA))))
        assertFalse("lam het roi thi thu gon", HangDeThi.moSan(n(de("A", DeThiTT.XONG, sao = 1, toiDa = 2))))

        assertEquals("đã làm 1/3", HangDeThi.demNhom(n(de("A", DeThiTT.XONG, sao = 1, toiDa = 2), de("B", DeThiTT.SAN), de("C", DeThiTT.KHOA))))
        assertEquals("đã làm 0/2, chưa tới phạm vi", HangDeThi.demNhom(n(de("A", DeThiTT.KHOA), de("B", DeThiTT.KHOA))))
    }

    /** Ten de that trong app (assets/nganhang/dethi*.json), rut gon trong nhom ky. */
    @Test
    fun ten_trong_nhom_bo_phan_ky_da_ghi_o_ten_nhom() {
        fun ten(t: String) = HangDeThi.tenTrongNhom(de("X", DeThiTT.SAN, ten = t))
        assertEquals("Số 4", ten("Đề giữa kì 1 số 4"))
        assertEquals("Số 10", ten("Đề cuối kì 2 số 10"))
        assertEquals("Đề cương: Đại số", ten("Đề cương học kì 1: Đại số"))
        assertEquals("Đề cương: Unit 1–2", ten("Đề cương học kì 1: Unit 1–2"))
        assertEquals("Khảo sát đầu năm, THCS – THPT Newton (Hà Nội)", ten("Đề khảo sát đầu năm, THCS – THPT Newton (Hà Nội)"))
        assertEquals("Minh hoạ năm 2025", ten("Đề minh hoạ vào 10 năm 2025"))
        assertEquals("Đề thi năm 2026", ten("Đề vào 10 năm 2026"))
        assertEquals("Tham khảo năm 2026, cụm 1 đề 1", ten("Đề tham khảo vào 10 năm 2026, cụm 1 đề 1"))
        assertEquals("ten khong theo khuon thi giu nguyen", "Đề luyện số 1", ten("Đề luyện số 1"))
    }

    @Test
    fun chi_hoi_dong_de_con_chua_bat_dau() {
        assertEquals(
            "Lê Hòa chưa bắt đầu đề này. Đóng thì đề biến khỏi trang Luyện tập của Lê Hòa, " +
                "và tablet không tự mở lại đề này nữa. Muốn mở lại thì bấm vào đề ở đây.",
            HangDeThi.hoiDong(de("A", DeThiTT.MO), con)
        )
        assertNull("con dang lam thi khong dong", HangDeThi.hoiDong(de("A", DeThiTT.DANG), con))
        assertNull(HangDeThi.hoiDong(de("A", DeThiTT.SAN), con))
        assertNull(HangDeThi.hoiDong(de("A", DeThiTT.XONG), con))
    }

    /** Mo nhieu de mot lan (8/12/2026): de nao co o tich trong hop "Xem đề". */
    @Test
    fun chi_tich_duoc_de_khong_dang_mo_va_khong_nop_hom_nay() {
        val bayGio = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 8, 21, 0, 0) }.timeInMillis
        val sangNay = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 8, 7, 0, 0) }.timeInMillis
        val homQua = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 7, 23, 50, 0) }.timeInMillis

        assertTrue(HangDeThi.chonDuoc(de("A", DeThiTT.SAN), bayGio))
        assertTrue("chua toi pham vi van tich duoc", HangDeThi.chonDuoc(de("A", DeThiTT.KHOA), bayGio))
        assertTrue(HangDeThi.chonDuoc(de("A", DeThiTT.XONG, sao = 1, toiDa = 2, nopLuc = homQua), bayGio))
        assertFalse(HangDeThi.chonDuoc(de("A", DeThiTT.MO), bayGio))
        assertFalse(HangDeThi.chonDuoc(de("A", DeThiTT.DANG), bayGio))
        assertFalse("nop hom nay thi tablet khong mo lai", HangDeThi.chonDuoc(de("A", DeThiTT.XONG, sao = 1, toiDa = 2, nopLuc = sangNay), bayGio))
        assertEquals(
            "nộp hôm nay, từ mai mới làm lại được",
            HangDeThi.dongPhu(de("A", DeThiTT.XONG, sao = 1, toiDa = 2, nopLuc = sangNay), con, bayGio)
        )
        assertEquals("nộp 07/12", HangDeThi.dongPhu(de("A", DeThiTT.XONG, sao = 1, toiDa = 2, nopLuc = homQua), con, bayGio))
    }

    @Test
    fun dem_nhom_ghi_so_de_dang_chon() {
        val n = HangDeThi.Nhom("CK1", "Cuối kỳ I", listOf(de("A", DeThiTT.KHOA), de("B", DeThiTT.KHOA)))
        assertEquals("đã làm 0/2, chưa tới phạm vi, chọn 2", HangDeThi.demNhom(n, 2))
        assertEquals("đã làm 0/2, chưa tới phạm vi", HangDeThi.demNhom(n, 0))
    }

    @Test
    fun hoi_lai_mo_nhieu_de_liet_ke_va_canh_bao() {
        val hoi = HangDeThi.hoiMo(
            listOf(
                de("TGK1-6", DeThiTT.SAN, ten = "Đề giữa kì 1 số 6"),
                de("TCK1-3", DeThiTT.KHOA, ten = "Đề cuối kì 1 số 3", thieu = "thiếu Bài 15–17"),
                de("TCK1-4", DeThiTT.KHOA, ten = "Đề cuối kì 1 số 4", thieu = "thiếu Bài 15–17"),
                de("TGK1-1", DeThiTT.XONG, ten = "Đề giữa kì 1 số 1", sao = 20, toiDa = 30)
            ),
            con
        )
        assertEquals("Mở 4 đề cho Lê Hòa?", hoi.tieuDe)
        assertEquals(listOf("Đề giữa kì 1 số 6", "Đề cuối kì 1 số 3", "Đề cuối kì 1 số 4", "Đề giữa kì 1 số 1"), hoi.cacTen)
        assertEquals(
            listOf(
                "2 đề chưa tới phạm vi: Đề cuối kì 1 số 3, Đề cuối kì 1 số 4. Tablet vẫn mở vì Ba Huy chủ động mở.",
                "Lê Hòa đã làm Đề giữa kì 1 số 1. Làm lại chỉ cộng phần sao hơn lần trước."
            ),
            hoi.canhBao
        )
        assertEquals("Đề nằm ở trang Luyện tập, Lê Hòa bấm Bắt đầu thì đồng hồ mới chạy.", hoi.ghiChu)
    }

    /** Mot de: tieu de ghi ten de, khong liet ke; de chua toi thi noi phan con thieu. */
    @Test
    fun hoi_lai_mo_mot_de_ghi_ten_trong_tieu_de() {
        val khoa = HangDeThi.hoiMo(listOf(de("TCK1-3", DeThiTT.KHOA, ten = "Đề cuối kì 1 số 3", thieu = "thiếu Bài 15–17")), con)
        assertEquals("Mở Đề cuối kì 1 số 3 cho Lê Hòa?", khoa.tieuDe)
        assertTrue(khoa.cacTen.isEmpty())
        assertEquals(listOf("Đề này chưa tới phạm vi (thiếu Bài 15–17). Tablet vẫn mở vì Ba Huy chủ động mở."), khoa.canhBao)

        val lam = HangDeThi.hoiMo(listOf(de("TGK1-1", DeThiTT.XONG, ten = "Đề giữa kì 1 số 1", sao = 20, toiDa = 30)), con)
        assertEquals(listOf("Lê Hòa đã làm đề này. Làm lại chỉ cộng phần sao hơn lần trước."), lam.canhBao)
        assertTrue(HangDeThi.hoiMo(listOf(de("TGK1-2", DeThiTT.SAN)), con).canhBao.isEmpty())
    }

    /**
     * Tablet mo phan lop 9 (30/11/2026): moi mon moi lop mot hang, hang lop 9 truoc, tieu de ghi lop.
     * Chua co de lop 9 thi tieu de nhu cu.
     */
    @Test
    fun co_de_lop_9_thi_tach_hang_theo_lop_va_ghi_lop() {
        val ds = listOf(
            de("TGK1-1", DeThiTT.XONG, mon = "Toán"),
            de("GK1-1", DeThiTT.SAN, mon = "Tiếng Anh"),
            de("TV10-1", DeThiTT.KHOA, mon = "Toán", lop = DeThiTT.LOP_9),
            de("VV10-1", DeThiTT.KHOA, mon = "Ngữ văn", lop = DeThiTT.LOP_9),
            de("T9GK1-1", DeThiTT.SAN, mon = "Toán", lop = DeThiTT.LOP_9)
        )
        val hang = HangDeThi.theoMon(ds)
        assertEquals(
            listOf("Đề thi thử Toán 9", "Đề thi thử Ngữ văn 9", "Đề thi thử Toán 8", "Đề thi thử Tiếng Anh 8"),
            hang.map { it.tenHang }
        )
        assertEquals(listOf("TV10-1", "T9GK1-1"), hang[0].cac.map { it.ma })
        assertEquals(hang.size, hang.map { it.khoa }.toSet().size)

        val chiLop8 = HangDeThi.theoMon(listOf(de("TGK1-1", DeThiTT.XONG), de("GK1-1", DeThiTT.SAN, mon = "Tiếng Anh")))
        assertEquals(listOf("Đề thi thử Toán", "Đề thi thử Tiếng Anh"), chiLop8.map { it.tenHang })
        assertEquals("Đề thi thử KHTN 9", HangDeThi.tieuDe("Khoa học tự nhiên", DeThiTT.LOP_9))
        assertEquals("Đề thi thử", HangDeThi.tieuDe("", DeThiTT.LOP_9))
    }
}

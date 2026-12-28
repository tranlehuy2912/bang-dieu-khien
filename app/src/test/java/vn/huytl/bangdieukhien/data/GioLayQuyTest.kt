package vn.huytl.bangdieukhien.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Gio lay quy (28/12/2026): doc ban sao o hop/caidat, ghi vao lenh CAIDAT, chu tren man Cai dat. */
class GioLayQuyTest {

    private val cuoiTuan = KhungQuy(true, 7, 17 * 60, 1, 20 * 60)

    @Test
    fun ghi_roi_doc_lai_ra_dung_khoang_do() {
        // Firestore tra so nguyen thanh Long.
        val m = GioLayQuy.luuFirestore(cuoiTuan).mapValues { (_, v) -> if (v is Int) v.toLong() else v }
        assertEquals(cuoiTuan, GioLayQuy.doc(m))
    }

    @Test
    fun tablet_ban_cu_hay_ban_ghi_hong_thi_an_dong_nay() {
        assertNull(GioLayQuy.doc(null))
        assertNull(GioLayQuy.doc(mapOf("bat" to true)))
        assertNull(GioLayQuy.doc(GioLayQuy.luuFirestore(cuoiTuan) + ("tuThu" to 8L)))
    }

    @Test
    fun chu_tren_man_cai_dat() {
        assertEquals("Từ 17:00 thứ bảy tới 20:00 chủ nhật", GioLayQuy.moTa(cuoiTuan))
        assertEquals("Lê Hòa không tự lấy được, chỉ Ba Huy cấp", GioLayQuy.moTa(cuoiTuan.copy(bat = false)))
        assertEquals("Khoảng này dài 27 tiếng mỗi tuần.", GioLayQuy.moTaDai(cuoiTuan))
        assertEquals("Khoảng này dài 1 tiếng 30 phút mỗi tuần.", GioLayQuy.moTaDai(KhungQuy(true, 4, 1080, 4, 1170)))
    }

    @Test
    fun ket_thuc_truoc_bat_dau_trong_cung_ngay_la_vat_qua_tuan_sau() {
        assertEquals(7 * 24 * 60 - 60, GioLayQuy.soPhut(KhungQuy(true, 7, 1080, 7, 1020)))
    }

    @Test
    fun bat_dau_trung_ket_thuc_thi_khong_cho_luu() {
        assertFalse(GioLayQuy.hopLe(KhungQuy(true, 7, 1020, 7, 1020)))
        assertTrue(GioLayQuy.hopLe(cuoiTuan))
    }
}

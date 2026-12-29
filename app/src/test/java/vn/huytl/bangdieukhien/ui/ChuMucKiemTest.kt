package vn.huytl.bangdieukhien.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.huytl.bangdieukhien.data.MucKiem

/** Nhom "Kiếm giờ chơi" o Cai dat (29/12/2026): doc ban sao tablet ghi, va chu tung dong. */
class ChuMucKiemTest {

    private val ds = MucKiem.MAC_DINH

    @Test
    fun doc_ban_sao_so_dang_long_thieu_thi_lay_mac_dinh() {
        val m = MucKiem.doc(mapOf("onLai" to 45L, "phanTram" to 50L, "tuVung" to 999L, "la" to 1L))!!
        assertEquals(45, m[MucKiem.ON_LAI])
        assertEquals(50, m[MucKiem.PHAN_TRAM])
        assertEquals(30, m[MucKiem.TU_VUNG])
        assertEquals(120, m[MucKiem.TREN_MAY])
        assertFalse("la" in m)
        // Tablet ban cu khong co truong nay: an ca nhom.
        assertNull(MucKiem.doc(null))
    }

    @Test
    fun phan_tram_nhan_vao_muc_toi_da_le_thi_lam_tron_xuong() {
        val nua = ds + (MucKiem.PHAN_TRAM to 50)
        assertEquals(15, MucKiem.thuc(nua, MucKiem.ON_LAI))
        assertEquals(60, MucKiem.thuc(nua, MucKiem.TREN_MAY))
        assertEquals(22, MucKiem.thuc(nua, MucKiem.CHUP_ANH))
        assertEquals(0, MucKiem.thuc(ds + (MucKiem.PHAN_TRAM to 0), MucKiem.TREN_MAY))
        assertEquals(30, MucKiem.thuc(ds, MucKiem.ON_LAI))
    }

    @Test
    fun khoang_go_duoc() {
        assertTrue(MucKiem.hopLe(MucKiem.ON_LAI, 0))
        assertTrue(MucKiem.hopLe(MucKiem.ON_LAI, 240))
        assertFalse(MucKiem.hopLe(MucKiem.ON_LAI, 241))
        assertFalse(MucKiem.hopLe(MucKiem.PHAN_TRAM, 101))
        assertFalse(MucKiem.hopLe("khac", 10))
    }

    @Test
    fun chu_tung_dong() {
        assertEquals("30 phút", ChuMucKiem.giaTri(ds, MucKiem.ON_LAI))
        assertEquals("Tối đa mỗi ngày, vượt thì vào quỹ", ChuMucKiem.phu(ds, MucKiem.ON_LAI))
        assertEquals("Tối đa mỗi ngày, vượt thì không tính", ChuMucKiem.phu(ds, MucKiem.CHUP_ANH))
        assertEquals("100%", ChuMucKiem.giaTri(ds, MucKiem.PHAN_TRAM))

        val nua = ds + (MucKiem.PHAN_TRAM to 50)
        assertEquals("30 phút", ChuMucKiem.giaTri(nua, MucKiem.ON_LAI))
        assertEquals("Đang cộng tối đa 15 phút, vượt thì vào quỹ", ChuMucKiem.phu(nua, MucKiem.ON_LAI))
        assertEquals("Trong ngày chỉ cộng 50% các mức tối đa dưới đây", ChuMucKiem.phu(nua, MucKiem.PHAN_TRAM))
    }

    /** Khong ghi "cộng tối đa 0 phút, vượt thì vào quỹ": doc nhu may hong. */
    @Test
    fun muc_0_thi_noi_thang_la_vao_quy() {
        val hetVe0 = ds + (MucKiem.PHAN_TRAM to 0)
        assertEquals("Trong ngày không cộng phút nào, làm trên máy thì vào quỹ", ChuMucKiem.phu(hetVe0, MucKiem.PHAN_TRAM))
        assertEquals("Làm được phút nào thì vào quỹ phút đó", ChuMucKiem.phu(hetVe0, MucKiem.TREN_MAY))
        assertEquals("Nộp bài chụp không được phút nào", ChuMucKiem.phu(hetVe0, MucKiem.CHUP_ANH))
        assertEquals("Làm được phút nào thì vào quỹ phút đó", ChuMucKiem.phu(ds + (MucKiem.ON_LAI to 0), MucKiem.ON_LAI))
    }
}

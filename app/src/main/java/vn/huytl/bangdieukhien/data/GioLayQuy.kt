package vn.huytl.bangdieukhien.data

import java.util.Calendar

/** Khoang Le Hoa duoc tu lay phut tu quy: tu [tu] cua thu [tuThu] toi [toi] cua thu [toiThu]. */
data class KhungQuy(val bat: Boolean, val tuThu: Int, val tu: Int, val toiThu: Int, val toi: Int)

/**
 * Gio lay quy cua tablet (anh Huy chot 28/12/2026), xem [Duong.F_GIO_LAY_QUY]: mot khoang lien, lap
 * lai moi tuan. Doc o hop/caidat, doi bang lenh CAIDAT; tablet la nguon su that (data/GioLayQuy.kt
 * cua nop-bai).
 *
 * Thu la so cua Calendar.DAY_OF_WEEK: 1 chu nhat, 2 thu hai ... 7 thu bay. Phut tinh tu 0 gio.
 */
object GioLayQuy {

    private const val NGAY = 24 * 60

    /** null khi khong co truong do (tablet ban cu) hay ban ghi hong: man Cai dat an dong nay. */
    fun doc(o: Any?): KhungQuy? {
        val m = o as? Map<*, *> ?: return null
        fun so(ten: String) = (m[ten] as? Number)?.toInt() ?: -1
        val k = KhungQuy(
            m[Duong.F_BAT] as? Boolean ?: return null,
            so(Duong.F_TU_THU), so(Duong.F_TU), so(Duong.F_TOI_THU), so(Duong.F_TOI)
        )
        val dung = k.tuThu in 1..7 && k.toiThu in 1..7 && k.tu in 0 until NGAY && k.toi in 0 until NGAY
        return if (dung) k else null
    }

    /** Dang ghi trong lenh CAIDAT gioLayQuy. */
    fun luuFirestore(k: KhungQuy): Map<String, Any> = mapOf(
        Duong.F_BAT to k.bat,
        Duong.F_TU_THU to k.tuThu, Duong.F_TU to k.tu,
        Duong.F_TOI_THU to k.toiThu, Duong.F_TOI to k.toi
    )

    /** Bat dau trung ket thuc thi khong biet la ca tuan hay khong luc nao: tablet khong nhan. */
    fun hopLe(k: KhungQuy): Boolean = k.tuThu != k.toiThu || k.tu != k.toi

    /** Do dai khoang, tinh bang phut. Gio ket thuc dung truoc gio bat dau thi khoang vat qua tuan sau. */
    fun soPhut(k: KhungQuy): Int {
        val a = (k.tuThu - 1) * NGAY + k.tu
        val b = (k.toiThu - 1) * NGAY + k.toi
        return Math.floorMod(b - a, 7 * NGAY)
    }

    /** "Từ 17:00 thứ bảy tới 20:00 chủ nhật", dong phu cua muc "Giờ lấy quỹ". */
    fun moTa(k: KhungQuy): String =
        if (!k.bat) "Lê Hòa không tự lấy được, chỉ Ba Huy cấp"
        else "Từ ${gio(k.tu)} ${ten(k.tuThu)} tới ${gio(k.toi)} ${ten(k.toiThu)}"

    /** "Khoảng này dài 27 tiếng mỗi tuần.", duoi hai hang chon trong hop. */
    fun moTaDai(k: KhungQuy): String {
        val p = soPhut(k)
        if (p == 0) return "Lúc kết thúc phải khác lúc bắt đầu."
        val dai = listOfNotNull(
            (p / 60).takeIf { it > 0 }?.let { "$it tiếng" },
            (p % 60).takeIf { it > 0 }?.let { "$it phút" }
        ).joinToString(" ")
        return "Khoảng này dài $dai mỗi tuần."
    }

    val THU_TU = listOf(
        Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY,
        Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY,
    )

    private fun ten(thu: Int) = GioDiHoc.tenThu(thu).replaceFirstChar { it.lowercase() }

    private fun gio(phut: Int) = "%02d:%02d".format(phut / 60, phut % 60)
}

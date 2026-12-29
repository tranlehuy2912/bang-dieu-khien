package vn.huytl.bangdieukhien.ui

import vn.huytl.bangdieukhien.data.MucKiem

/**
 * Chu cua nhom "Kiếm giờ chơi" o tab Cai dat (29/12/2026), xem [MucKiem]. Tach khoi CaiDatFragment
 * de test duoc ma khong can man hinh.
 */
object ChuMucKiem {

    private fun phanTram(ds: Map<String, Int>) = ds[MucKiem.PHAN_TRAM] ?: 100

    /** Chu ben phai dong: "50%", "120 phút". La so Ba Huy go, chua nhan phan tram. */
    fun giaTri(ds: Map<String, Int>, ten: String): String =
        if (ten == MucKiem.PHAN_TRAM) "${phanTram(ds)}%" else "${ds[ten] ?: 0} phút"

    /**
     * Dong nho duoi ten. Dang giam phan tram thi noi luon so phut that su cong: Ba Huy khoi tu nhan,
     * va biet vi sao Le Hoa chi duoc 15 phut khi muc ghi 30.
     */
    fun phu(ds: Map<String, Int>, ten: String): String {
        val pt = phanTram(ds)
        if (ten == MucKiem.PHAN_TRAM) return when (pt) {
            100 -> "Trong ngày cộng đủ các mức tối đa dưới đây"
            0 -> "Trong ngày không cộng phút nào, làm trên máy thì vào quỹ"
            else -> "Trong ngày chỉ cộng $pt% các mức tối đa dưới đây"
        }
        val anh = ten == MucKiem.CHUP_ANH
        val thuc = MucKiem.thuc(ds, ten)
        val vuot = if (anh) "vượt thì không tính" else "vượt thì vào quỹ"
        return when {
            thuc == 0 -> if (anh) "Nộp bài chụp không được phút nào" else "Làm được phút nào thì vào quỹ phút đó"
            pt == 100 -> "Tối đa mỗi ngày, $vuot"
            else -> "Đang cộng tối đa $thuc phút, $vuot"
        }
    }

    /** Dong chu trong hop go so. */
    fun loiNhan(ten: String): String =
        if (ten == MucKiem.PHAN_TRAM) "Từ 0 tới 100. Số này nhân vào mức tối đa của cả năm phần."
        else "Từ 0 tới ${MucKiem.PHUT_TOI_DA} phút mỗi ngày."
}

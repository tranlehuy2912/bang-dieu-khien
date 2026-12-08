package vn.huytl.bangdieukhien.ui

import vn.huytl.bangdieukhien.data.DeThiTT
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Cac hang "Đề thi thử <môn>" o tab Gio choi (1/10/2026): xep hang theo mon, tieu de, dong tom
 * tat, chu tinh trang tung de trong danh sach "Xem đề", va cau hoi lai truoc khi mo mot de.
 *
 * VI SAO MOI MON MOT HANG. Truoc ngay do tablet chi co de Tieng Anh, va man Bang co dung mot
 * hang "Đề thi thử Tiếng Anh" ve san trong layout. Tu 1/10/2026 tablet them de Toan, KHTN, va Ba
 * Huy chot moi mon toi da mot de dang mo, de sau cua mon nao mo tu hom sau ngay nop de truoc cua
 * chinh mon do. Gop ca ba mon vao mot hang thi "Đã làm 3/20 đề" khong noi duoc mon nao dang mo,
 * mon nao con cho lop hoc toi dau.
 *
 * May nay khong tu tinh luat mo de: de Toan, KHTN mo theo moc "Lớp đã học tới" cua tung phan, va
 * moc do chi tablet biet. Tablet viet san chu pham vi va phan con thieu ([DeThiTT.phamVi],
 * [DeThiTT.thieu]), o day chi ghep chu.
 *
 * Tach khoi BangFragment de test duoc thu tu va cau chu ma khong can man hinh, y nhu [GioRieng].
 *
 * GOM THEO KY VA DONG DE (8/12/2026, Ba Huy chon phuong an A trong ban ve so sanh). Truoc ngay do
 * dong tom tat chi ghi mot de dang mo ([firstOrNull]), Ba Huy mo them hai de nua thi the van chi
 * hien mot; hop "Xem đề" la mot danh sach tron (Toan 8 co 39 dong, Toan 9 co 127 dong), cung mot
 * kieu chu, tinh trang nam cuoi dong dai. Nay the ghi moi de dang mo, moi de mot dong kem nhan
 * mau ([cacDangMo], [nhan]); hop dua de dang mo len dau, chia theo ky ([nhomTheoKy]: giua ky I,
 * cuoi ky I, giua ky II, cuoi ky II, vao lop 10) doc tu ma de, ky khong con de mo duoc thi thu
 * gon ([moSan]). Bam de dang mo ma con chua bat dau thi hoi dong de ([hoiDong], lenh DONGDETHI).
 *
 * MO NHIEU DE MOT LAN (8/12/2026, Ba Huy chot theo ban mau mau-mo-nhieu-de.html). Truoc do moi lan
 * chi mo duoc mot de: bam de, hoi lai, gui MODETHI, muon mo nam de thi lam lai nam lan. Nay moi de
 * mo duoc co o tich ([chonDuoc]), tich o o ten ky la chon ca ky, roi bam "Mở N đề": hoi lai mot lan
 * ([hoiMo]) va gui mot lenh MOCACDETHI.
 *
 * LOP 9 (30/11/2026, Ba Huy chot). Tablet mo phan lop 9 thi gui ca de lop 9 (truong lop cua tung de,
 * [DeThiTT.lop]). Luc do moi mon moi lop mot hang, hang lop 9 truoc vi la lop dang hoc, va tieu de
 * ghi ro lop ("Đề thi thử Toán 9", "Đề thi thử Toán 8"). Chua co de lop 9 nao thi hang va tieu de
 * y nhu truoc.
 */
object HangDeThi {

    private const val TOAN = "Toán"
    private const val KHTN = "Khoa học tự nhiên"

    /**
     * Thu tu hang tren man Bang. Mon la (tablet ban moi hon them mon) xep sau, theo thu tu gap. Ngu
     * van co de tu lop 9 (de thi vao lop 10, 30/11/2026).
     */
    private val THU_TU = listOf(TOAN, KHTN, DeThiTT.MON_ANH, "Ngữ văn")

    private val VN = Locale.forLanguageTag("vi-VN")

    /**
     * Mot hang: ten mon nhu tablet gui, cac de cua mon do theo thu tu tablet gui, lop cua cac de, va
     * [ghiLop]: tieu de co ghi lop khong (khi danh sach co de lop 9).
     */
    data class Mon(
        val mon: String,
        val cac: List<DeThiTT>,
        val lop: Int = DeThiTT.LOP_8,
        val ghiLop: Boolean = false
    ) {
        /** Khoa cua hang trong BangFragment: mot mon co the co hai hang, lop 8 va lop 9. */
        val khoa: String get() = "$mon|$lop"

        /** Tieu de cua hang: "Đề thi thử Toán", hay "Đề thi thử Toán 9" khi [ghiLop]. */
        val tenHang: String get() = HangDeThi.tieuDe(mon, if (ghiLop) lop else null)
    }

    /**
     * Gom de theo mon va lop, moi mon moi lop mot hang: Toan, KHTN, Tieng Anh, Ngu van, roi toi mon
     * la; co de lop 9 thi cac hang lop 9 dung truoc cac hang lop 8. Mon khong co de nao thi khong
     * co hang. Trong mot hang, de giu thu tu tablet gui (thu tu trong bo de).
     */
    fun theoMon(ds: List<DeThiTT>): List<Mon> {
        val ghiLop = ds.any { it.lop != DeThiTT.LOP_8 }
        return ds.groupBy { it.mon to it.lop }
            .map { (k, cac) -> Mon(k.first, cac, k.second, ghiLop) }
            .sortedWith(compareBy({ -it.lop }, { THU_TU.indexOf(it.mon).let { i -> if (i < 0) THU_TU.size else i } }))
    }

    /**
     * "Đề thi thử Toán", "Đề thi thử KHTN", "Đề thi thử Tiếng Anh". KHTN viet tat vi ten day du
     * dai qua cho dong chu nho canh nut. Tablet khong ghi mon thi chi con "Đề thi thử". [lop] khac
     * null thi them lop sau ten mon: "Đề thi thử Toán 9" (30/11/2026).
     */
    fun tieuDe(mon: String, lop: Int? = null): String {
        val goc = when (mon) {
            "" -> "Đề thi thử"
            KHTN -> "Đề thi thử KHTN"
            else -> "Đề thi thử $mon"
        }
        return if (lop == null || mon.isEmpty()) goc else "$goc $lop"
    }

    /**
     * Dong chu cuoi hang: "Đã làm 1/4 đề". Tu 8/12/2026 de dang mo khong nam o dong nay nua ma
     * moi de mot dong rieng phia tren ([cacDangMo]): truoc do dong nay ghi "Đề giữa kì 1 số 2 đang
     * làm · Đã làm 1/4 đề", chi mot de, nen de mo them khong hien.
     *
     * Chua de nao mo duoc va chua lam de nao (moi de deu KHOA) thi "Đã làm 0/4 đề" khong noi
     * duoc gi, nen dong nay noi de hep nhat se mo khi nao, bang dung chu pham vi tablet gui:
     * "Mở khi lớp học Đại số tới Bài 9, Hình học tới Bài 14", giong dong de khoa o trang Luyen
     * tap tren tablet. Hep nhat theo [DeThiTT.doRong] tablet tinh; khong biet (-1) thi xep sau,
     * bang nhau thi lay de dung truoc trong bo de. Phan con thieu cu the nam o danh sach "Xem
     * đề": may nay khong tach chu [DeThiTT.thieu] ra, de tablet doi cach viet cung khong hong.
     */
    fun tomTat(cac: List<DeThiTT>): String {
        val mo = cac.firstOrNull { it.tt == DeThiTT.MO || it.tt == DeThiTT.DANG }
        val daLam = cac.count { it.daNop }
        if (mo == null && daLam == 0 && cac.none { it.tt == DeThiTT.SAN || it.tt == DeThiTT.XONG }) {
            cac.filter { it.tt == DeThiTT.KHOA }
                .minByOrNull { if (it.doRong >= 0) it.doRong else Int.MAX_VALUE }
                ?.phamVi?.takeIf { it.isNotBlank() }
                ?.let { return "Mở khi lớp học $it" }
        }
        return "Đã làm $daLam/${cac.size} đề"
    }

    /** Cac de dang mo tren tablet (chua bat dau hay dang lam), theo thu tu tablet gui. */
    fun cacDangMo(cac: List<DeThiTT>): List<DeThiTT> =
        cac.filter { it.tt == DeThiTT.MO || it.tt == DeThiTT.DANG }

    /**
     * Nhan mau cua mot de: "Đang làm", "Đang mở", "Mở được", "Chưa tới", "Đã làm 41/55 ★". Mau do
     * [HopDeThi.datNhan] dat theo [DeThiTT.tt]. Tinh trang la (tablet ban moi hon them loai) thi
     * hien nguyen ten loai, y nhu [Dinh.lenh], con hon mot nhan trong.
     */
    fun nhan(d: DeThiTT): String = when (d.tt) {
        DeThiTT.KHOA -> "Chưa tới"
        DeThiTT.SAN -> "Mở được"
        DeThiTT.MO -> "Đang mở"
        DeThiTT.DANG -> "Đang làm"
        DeThiTT.XONG -> if (d.daNop) "Đã làm ${d.sao}/${d.toiDa} ★" else "Đã làm"
        else -> d.tt.lowercase(VN).replaceFirstChar { it.titlecase(VN) }.ifEmpty { "Chưa rõ" }
    }

    /**
     * Dong chu nho duoi ten de trong hop, rong khi khong co gi them: phan lop con thieu (de chua
     * toi pham vi), ngay nop (de da lam), con chua bat dau (de dang mo), va de Ba Huy da dong.
     *
     * Phan thieu ghi nguyen chu tablet gui ("thiếu Bài 15–17"), de Ba Huy thay ngay phai cho lop
     * hoc toi dau. Tablet ban cu khong gui phan thieu, luc do ghi pham vi.
     */
    fun dongPhu(d: DeThiTT, con: String, bayGio: Long = System.currentTimeMillis()): String = listOfNotNull(
        when (d.tt) {
            DeThiTT.KHOA -> d.thieu.ifBlank { d.phamVi.takeIf { it.isNotBlank() }?.let { "cần ${canHoc(it)}" }.orEmpty() }
            DeThiTT.MO -> "$con chưa bắt đầu"
            DeThiTT.XONG -> if (nopHomNay(d, bayGio)) "nộp hôm nay, từ mai mới làm lại được"
                else d.nopLuc.takeIf { it > 0L }?.let { "nộp ${ngay(it)}" }
            else -> null
        }?.takeIf { it.isNotBlank() },
        if (d.daDong) "Ba Huy đã đóng, tablet không tự mở lại" else null
    ).joinToString(", ")

    /** Mot nhom de trong hop "Xem đề": mot ky, hay "Đề khác" cho de khong doc ra ky. */
    data class Nhom(val ky: String, val ten: String, val cac: List<DeThiTT>)

    /**
     * Ky doc tu ma de, giong DeThi.kyCuaMa ben tablet: "TGK1-2" ra "GK1", "T9CK2-DC1" ra "CK2",
     * "TV10-5" ra "V10". De cuong va de khao sat nam trong ky cua ma.
     */
    private val KY = Regex("""(GK|CK)[12]|V10""")
    private val CAC_KY = listOf(
        "GK1" to "Giữa kỳ I", "CK1" to "Cuối kỳ I", "GK2" to "Giữa kỳ II", "CK2" to "Cuối kỳ II",
        "V10" to "Vào lớp 10"
    )

    /**
     * Chia de cua mot hang theo ky, thu tu ky trong nam hoc; trong mot ky giu thu tu tablet gui.
     * Ma khong doc ra ky (tablet ban moi hon them loai de) thi vao nhom "Đề khác" o cuoi, khong
     * de mat de nao. Ky khong co de thi khong co nhom.
     */
    fun nhomTheoKy(cac: List<DeThiTT>): List<Nhom> {
        val theoKy = cac.groupBy { KY.find(it.ma)?.value.orEmpty() }
        val biet = CAC_KY.mapNotNull { (k, ten) -> theoKy[k]?.let { Nhom(k, ten, it) } }
        val khac = cac.filter { d -> CAC_KY.none { it.first == KY.find(d.ma)?.value } }
        return if (khac.isEmpty()) biet else biet + Nhom("", "Đề khác", khac)
    }

    /**
     * Nhom mo san khi vua mo hop: co de mo duoc, dang mo hay dang lam. Nhom toan de chua toi pham
     * vi hay da lam het thi thu gon, Ba Huy bam ten nhom de xem.
     */
    fun moSan(n: Nhom): Boolean =
        n.cac.any { it.tt == DeThiTT.SAN || it.tt == DeThiTT.MO || it.tt == DeThiTT.DANG }

    /**
     * Chu ben phai ten nhom: "đã làm 4/8", them ", chưa tới phạm vi" khi ca nhom chua toi, va
     * ", chọn 2" khi Ba Huy dang tich [soChon] de trong nhom (de nhom thu gon van thay minh da tich).
     */
    fun demNhom(n: Nhom, soChon: Int = 0): String {
        val lam = n.cac.count { it.daNop || it.tt == DeThiTT.XONG }
        val chuaToi = n.cac.all { it.tt == DeThiTT.KHOA }
        return "đã làm $lam/${n.cac.size}" + (if (chuaToi) ", chưa tới phạm vi" else "") +
            if (soChon > 0) ", chọn $soChon" else ""
    }

    /**
     * De nop trong ngay hom nay (theo gio may nay): tablet khong cho mo lai toi hom sau
     * (GiaiDe.moDeThi ben tablet), nen o day khong cho tich.
     */
    fun nopHomNay(d: DeThiTT, bayGio: Long = System.currentTimeMillis()): Boolean =
        d.tt == DeThiTT.XONG && d.nopLuc > 0L && ngayMa(d.nopLuc) == ngayMa(bayGio)

    /**
     * De co o tich trong hop "Xem đề": moi de tru de dang mo (bam vao la hoi dong de) va de vua nop
     * hom nay. Ca de chua toi pham vi cung tich duoc, vi Ba Huy chu dong mo; cau hoi lai noi ro.
     */
    fun chonDuoc(d: DeThiTT, bayGio: Long = System.currentTimeMillis()): Boolean =
        d.tt != DeThiTT.MO && d.tt != DeThiTT.DANG && !nopHomNay(d, bayGio)

    /** Cau hoi lai truoc khi mo cac de da tich: tieu de, ten tung de, cac canh bao, mot cau ghi chu. */
    data class HoiMo(val tieuDe: String, val cacTen: List<String>, val canhBao: List<String>, val ghiChu: String)

    /**
     * Hoi lai mot lan truoc khi gui MOCACDETHI. Mot de thi tieu de ghi luon ten de, khong liet ke.
     * Canh bao giu y cua cau hoi lai cu (truoc 8/12/2026 moi de hoi mot cau): de chua toi pham vi
     * thi noi tablet van mo, de con da lam thi nhac lam lai chi cong phan sao hon lan truoc.
     */
    fun hoiMo(cac: List<DeThiTT>, con: String): HoiMo {
        val tieuDe = cac.singleOrNull()?.let { "Mở ${it.ten} cho $con?" } ?: "Mở ${cac.size} đề cho $con?"
        val cacTen = if (cac.size == 1) emptyList() else cac.map { it.ten }
        val canh = mutableListOf<String>()
        val khoa = cac.filter { it.tt == DeThiTT.KHOA }
        if (khoa.isNotEmpty()) {
            val dau = if (cac.size == 1) "Đề này chưa tới phạm vi" else "${khoa.size} đề chưa tới phạm vi: ${khoa.joinToString(", ") { it.ten }}"
            val thieu = khoa.singleOrNull()?.thieu?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
            canh += "$dau$thieu. Tablet vẫn mở vì Ba Huy chủ động mở."
        }
        val lam = cac.filter { it.tt == DeThiTT.XONG }
        if (lam.isNotEmpty()) {
            val ten = if (cac.size == 1) "đề này" else lam.joinToString(", ") { it.ten }
            canh += "$con đã làm $ten. Làm lại chỉ cộng phần sao hơn lần trước."
        }
        return HoiMo(tieuDe, cacTen, canh, "Đề nằm ở trang Luyện tập, $con bấm Bắt đầu thì đồng hồ mới chạy.")
    }

    /**
     * Ten de trong nhom ky, bo phan nhom da noi: "Đề giữa kì 1 số 4" ra "Số 4", "Đề cương học kì 1:
     * Đại số" ra "Đề cương: Đại số", "Đề tham khảo vào 10 năm 2026, cụm 1 đề 1" ra "Tham khảo năm
     * 2026, cụm 1 đề 1", "Đề vào 10 năm 2025" ra "Đề thi năm 2025". Ten khong theo khuon nao thi giu
     * nguyen. Phan "Đang mở trên tablet" va the dung ten day du, vi o do khong co ten ky dung tren.
     */
    fun tenTrongNhom(d: DeThiTT): String {
        val t = d.ten.trim()
        SO_TRONG_KY.matchEntire(t)?.let { return it.groupValues[2].replaceFirstChar { c -> c.titlecase(VN) } }
        DE_CUONG.matchEntire(t)?.let { return "Đề cương: ${it.groupValues[1]}" }
        if (t.startsWith("Đề khảo sát")) return t.removePrefix("Đề ").replaceFirstChar { it.titlecase(VN) }
        if ("vào 10 " in t) {
            val gon = t.removePrefix("Đề ").replace("vào 10 ", "")
            return if (gon.startsWith("năm ")) "Đề thi $gon" else gon.replaceFirstChar { it.titlecase(VN) }
        }
        return t
    }

    private val SO_TRONG_KY = Regex("""Đề (giữa|cuối) kì \d+ (số .+)""")
    private val DE_CUONG = Regex("""Đề cương học kì \d+: (.+)""")

    /**
     * Cau hoi truoc khi dong mot de dang mo (8/12/2026). null khi khong dong duoc: chi de con chua
     * bam Bat dau ([DeThiTT.MO]) moi dong, Ba Huy chot khong bo phan con dang lam do.
     */
    fun hoiDong(d: DeThiTT, con: String): String? =
        if (d.tt != DeThiTT.MO) null
        else "$con chưa bắt đầu đề này. Đóng thì đề biến khỏi trang Luyện tập của $con, " +
            "và tablet không tự mở lại đề này nữa. Muốn mở lại thì bấm vào đề ở đây."

    /** "tới Unit 3" (de Tieng Anh, pham vi khong co ten phan) thanh "học tới Unit 3" cho xuoi cau. */
    private fun canHoc(phamVi: String): String =
        if (phamVi.startsWith("tới ")) "học $phamVi" else phamVi

    /** "28/09", theo gio may nay. */
    private fun ngay(luc: Long): String = SimpleDateFormat("dd/MM", VN).format(Date(luc))

    /** "20261208": de so hai moc co cung mot ngay khong, theo gio may nay. */
    private fun ngayMa(luc: Long): String = SimpleDateFormat("yyyyMMdd", VN).format(Date(luc))
}

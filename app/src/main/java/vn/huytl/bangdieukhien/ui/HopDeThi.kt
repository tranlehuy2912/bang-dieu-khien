package vn.huytl.bangdieukhien.ui

import android.content.Context
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import vn.huytl.bangdieukhien.R
import vn.huytl.bangdieukhien.data.DeThiTT
import vn.huytl.bangdieukhien.databinding.HopDeThiBinding
import vn.huytl.bangdieukhien.databinding.ItemDeThiDongBinding
import vn.huytl.bangdieukhien.databinding.ItemDeThiNhomBinding

/**
 * Hop "Xem đề" cua mot hang de thi thu o tab Gio choi (8/12/2026, Ba Huy chon phuong an A trong
 * ban ve so sanh), va nhan mau tinh trang dung chung voi cac dong de dang mo tren the.
 *
 * Truoc ngay do hop la mot danh sach tron (MaterialAlertDialog setItems): moi de mot dong "Đề giữa
 * kì 1 số 2 · đã làm 21/11, 25/30 ★", cung mot kieu chu. Toan 8 co 39 dong, Toan 9 co 127 dong,
 * nen Ba Huy khong nhin ra de nao dang mo, de nao giua ky, de nao cuoi ky. Nay hop co:
 *  - nhom "Đang mở trên tablet" o tren cung (khi co de dang mo), ten de day du;
 *  - moi ky mot nhom (thu tu va ten nhom o [HangDeThi.nhomTheoKy]), ten de rut gon ("Số 4"); nhom
 *    khong con de mo duoc thi thu gon luc mo hop, bam ten nhom de mo hay thu;
 *  - moi de mot nhan mau ben phai va mot dong chu nho (phan con thieu, ngay nop, da dong);
 *  - (8/12/2026, mo nhieu de mot lan) moi de mo duoc mot o tich ([HangDeThi.chonDuoc]), o o ten ky
 *    chon hay bo ca ky, nut "Mở N đề" o chan hop. Bam de la tich hay bo tich; bam de dang mo thi
 *    van hoi dong de. Bam "Mở N đề" thi hoi lai mot lan ([hoiMo]) roi moi gui lenh.
 *
 * Chu va luat nhom nam o [HangDeThi] de test khong can man hinh; o day chi dung view.
 */
object HopDeThi {

    /**
     * Mo hop cho cac de [cac] cua mot hang. Bam de dang mo thi dong hop roi goi [bamDeMo] (hoi dong
     * de, hay noi con dang lam). Bam "Mở N đề" thi dong hop roi goi [moCac] voi cac de da tich, theo
     * thu tu tablet gui.
     */
    fun hien(
        context: Context,
        tieuDe: String,
        cac: List<DeThiTT>,
        con: String,
        bamDeMo: (DeThiTT) -> Unit,
        moCac: (List<DeThiTT>) -> Unit
    ) {
        val lop = LayoutInflater.from(context)
        val hop = HopDeThiBinding.inflate(lop)
        val nhom = HangDeThi.nhomTheoKy(cac)
        val bayGio = System.currentTimeMillis()
        // Nhom nao dang mo va de nao dang tich, chi song trong lan mo hop nay.
        val mo = nhom.associate { it.ky to HangDeThi.moSan(it) }.toMutableMap()
        val chon = linkedSetOf<String>()
        var dlg: AlertDialog? = null
        fun duoc(d: DeThiTT) = HangDeThi.chonDuoc(d, bayGio)

        fun veNut() {
            val nut = dlg?.getButton(DialogInterface.BUTTON_POSITIVE) ?: return
            nut.isEnabled = chon.isNotEmpty()
            nut.text = if (chon.isEmpty()) "Mở đề" else "Mở ${chon.size} đề"
        }

        lateinit var ve: () -> Unit

        fun dongDe(d: DeThiTT, dau: Boolean) {
            val h = ItemDeThiDongBinding.inflate(lop, hop.khungDe, false)
            h.tenDe.text = if (dau) d.ten else HangDeThi.tenTrongNhom(d)
            val phu = HangDeThi.dongPhu(d, con, bayGio)
            h.phuDe.text = phu
            h.phuDe.visibility = if (phu.isEmpty()) View.GONE else View.VISIBLE
            datNhan(h.nhanTT, d)
            when {
                // Nhom "Đang mở" khong co o tich: bam la hoi dong de.
                dau -> h.oTich.visibility = View.GONE
                duoc(d) -> datO(h.oTich, if (d.ma in chon) O.TICH else O.TRONG)
                // Giu cho trong de ten cac de thang hang.
                else -> h.oTich.visibility = View.INVISIBLE
            }
            h.root.setOnClickListener {
                when {
                    d.tt == DeThiTT.MO || d.tt == DeThiTT.DANG -> { dlg?.dismiss(); bamDeMo(d) }
                    duoc(d) -> {
                        if (!chon.remove(d.ma)) chon += d.ma
                        ve()
                    }
                }
            }
            hop.khungDe.addView(h.root)
        }

        ve = {
            hop.khungDe.removeAllViews()
            val dangMo = HangDeThi.cacDangMo(cac)
            if (dangMo.isNotEmpty()) {
                val h = ItemDeThiNhomBinding.inflate(lop, hop.khungDe, false)
                h.root.setBackgroundColor(ContextCompat.getColor(context, R.color.brand_soft))
                h.oTich.visibility = View.GONE
                h.muiNhom.visibility = View.GONE
                h.tenNhom.text = "Đang mở trên tablet"
                h.demNhom.text = "${dangMo.size} đề"
                hop.khungDe.addView(h.root)
                dangMo.forEach { dongDe(it, dau = true) }
            }
            nhom.forEach { n ->
                val h = ItemDeThiNhomBinding.inflate(lop, hop.khungDe, false)
                val dangMoNhom = mo[n.ky] == true
                val cacDuoc = n.cac.filter { duoc(it) }
                val soChon = cacDuoc.count { it.ma in chon }
                h.muiNhom.text = if (dangMoNhom) "▼" else "▶"
                h.tenNhom.text = n.ten
                h.demNhom.text = HangDeThi.demNhom(n, soChon)
                if (cacDuoc.isEmpty()) {
                    h.oTich.visibility = View.INVISIBLE
                } else {
                    datO(h.oTich, when (soChon) { 0 -> O.TRONG; cacDuoc.size -> O.TICH; else -> O.MOT_PHAN })
                    // Bam o tich: tich het, hay bo het khi da tich du. Khong mo hay thu nhom.
                    h.oTich.setOnClickListener {
                        if (soChon == cacDuoc.size) cacDuoc.forEach { chon.remove(it.ma) }
                        else cacDuoc.forEach { chon += it.ma }
                        ve()
                    }
                }
                h.root.setOnClickListener {
                    mo[n.ky] = !dangMoNhom
                    ve()
                }
                hop.khungDe.addView(h.root)
                if (dangMoNhom) n.cac.forEach { dongDe(it, dau = false) }
            }
            veNut()
        }

        ve()
        dlg = MaterialAlertDialogBuilder(context)
            .setTitle(tieuDe)
            .setView(hop.root)
            .setNegativeButton(R.string.huy, null)
            // Bam gan lai sau show() de doi chu, sang tat theo so de dang tich.
            .setPositiveButton("Mở đề", null)
            .show()
        dlg?.getButton(DialogInterface.BUTTON_POSITIVE)?.setOnClickListener {
            val ds = cac.filter { it.ma in chon }
            if (ds.isEmpty()) return@setOnClickListener
            dlg?.dismiss()
            moCac(ds)
        }
        veNut()
    }

    /**
     * Hoi lai mot lan truoc khi mo cac de da tich: ten tung de, canh bao nen vang (de chua toi pham
     * vi, de con da lam), mot cau ghi chu. Chu o [HangDeThi.hoiMo]. Bam "Mở" thi goi [mo].
     */
    fun hoiMo(context: Context, cac: List<DeThiTT>, con: String, mo: () -> Unit) {
        val hoi = HangDeThi.hoiMo(cac, con)
        val dp = context.resources.displayMetrics.density
        fun Int.dp() = (this * dp).toInt()
        val khung = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24.dp(), 4.dp(), 24.dp(), 0)
        }
        fun chu(text: String, mau: Int, co: Float = 14f) = TextView(context).apply {
            this.text = text
            setTextColor(ContextCompat.getColor(context, mau))
            textSize = co
            setLineSpacing(2f * dp, 1f)
        }
        if (hoi.cacTen.isNotEmpty()) {
            khung.addView(chu(hoi.cacTen.joinToString("\n") { "•  $it" }, R.color.ink, 15f))
        }
        hoi.canhBao.forEach { c ->
            khung.addView(chu(c, R.color.wait_ink, 13f).apply {
                background = GradientDrawable().apply {
                    cornerRadius = 12.dp().toFloat()
                    setColor(ContextCompat.getColor(context, R.color.wait_soft))
                }
                setPadding(10.dp(), 8.dp(), 10.dp(), 8.dp())
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 10.dp()
            })
        }
        khung.addView(chu(hoi.ghiChu, R.color.ink_soft), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 10.dp() })
        MaterialAlertDialogBuilder(context)
            .setTitle(hoi.tieuDe)
            .setView(ScrollView(context).apply { addView(khung) })
            .setPositiveButton(if (cac.size == 1) "Mở đề" else "Mở ${cac.size} đề") { _, _ -> mo() }
            .setNegativeButton(R.string.huy, null)
            .show()
    }

    private enum class O { TRONG, TICH, MOT_PHAN }

    /** Ve o tich: trong (vien xanh nhat), tich (nen xanh, dau tich trang), mot phan (gach ngang). */
    private fun datO(tv: TextView, o: O) {
        val ct = tv.context
        val dp = ct.resources.displayMetrics.density
        tv.visibility = View.VISIBLE
        tv.text = when (o) { O.TICH -> "✓"; O.MOT_PHAN -> "–"; O.TRONG -> "" }
        tv.setTextColor(ContextCompat.getColor(ct, if (o == O.MOT_PHAN) R.color.brand else android.R.color.white))
        tv.background = GradientDrawable().apply {
            cornerRadius = 6 * dp
            setColor(ContextCompat.getColor(ct, when (o) { O.TICH -> R.color.brand; O.MOT_PHAN -> R.color.brand_soft; O.TRONG -> R.color.surface }))
            setStroke((2 * dp).toInt(), ContextCompat.getColor(ct, if (o == O.TRONG) R.color.vien_san else R.color.brand))
        }
    }

    /**
     * Chu va mau nhan tinh trang: xanh la dac "Đang làm", xanh duong dac "Đang mở", trang vien
     * xanh "Mở được", xanh la nhat "Đã làm", xam "Chưa tới". Cung mau voi ban ve anh Huy chon.
     */
    fun datNhan(tv: TextView, d: DeThiTT) {
        val ct = tv.context
        fun mau(id: Int) = ContextCompat.getColor(ct, id)
        var vien: Int? = null
        val (nen, chu) = when (d.tt) {
            DeThiTT.DANG -> mau(R.color.ok) to Color.WHITE
            DeThiTT.MO -> mau(R.color.brand) to Color.WHITE
            DeThiTT.SAN -> {
                vien = mau(R.color.vien_san)
                mau(R.color.surface) to mau(R.color.brand_dark)
            }
            DeThiTT.XONG -> mau(R.color.ok_soft) to mau(R.color.ok_ink)
            else -> mau(R.color.line) to mau(R.color.ink_mo)
        }
        tv.text = HangDeThi.nhan(d)
        tv.setTextColor(chu)
        tv.background = GradientDrawable().apply {
            cornerRadius = dp(ct, 10).toFloat()
            setColor(nen)
            vien?.let { setStroke((1.5f * ct.resources.displayMetrics.density).toInt().coerceAtLeast(1), it) }
        }
    }

    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()
}

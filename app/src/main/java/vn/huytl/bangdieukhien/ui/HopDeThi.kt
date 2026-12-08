package vn.huytl.bangdieukhien.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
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
 *  - moi de mot nhan mau ben phai va mot dong chu nho (phan con thieu, ngay nop, da dong).
 *
 * Chu va luat nhom nam o [HangDeThi] de test khong can man hinh; o day chi dung view.
 */
object HopDeThi {

    /**
     * Mo hop cho cac de [cac] cua mot hang. Bam mot de thi dong hop roi goi [bam]: BangFragment
     * hoi mo de hay hoi dong de tuy tinh trang.
     */
    fun hien(context: Context, tieuDe: String, cac: List<DeThiTT>, con: String, bam: (DeThiTT) -> Unit) {
        val lop = LayoutInflater.from(context)
        val hop = HopDeThiBinding.inflate(lop)
        val nhom = HangDeThi.nhomTheoKy(cac)
        // Nhom nao dang mo, chi song trong lan mo hop nay.
        val mo = nhom.associate { it.ky to HangDeThi.moSan(it) }.toMutableMap()
        var dlg: AlertDialog? = null

        fun dongDe(d: DeThiTT, tenDayDu: Boolean, sau: Boolean) {
            val h = ItemDeThiDongBinding.inflate(lop, hop.khungDe, false)
            h.tenDe.text = if (tenDayDu) d.ten else HangDeThi.tenTrongNhom(d)
            val phu = HangDeThi.dongPhu(d, con)
            h.phuDe.text = phu
            h.phuDe.visibility = if (phu.isEmpty()) View.GONE else View.VISIBLE
            datNhan(h.nhanTT, d)
            // Nhom "Đang mở" khong co mui ten, nen hang cua no lui vao it hon.
            if (!sau) h.root.setPaddingRelative(dp(context, 20), h.root.paddingTop, h.root.paddingEnd, h.root.paddingBottom)
            h.root.setOnClickListener { dlg?.dismiss(); bam(d) }
            hop.khungDe.addView(h.root)
        }

        fun ve() {
            hop.khungDe.removeAllViews()
            val dangMo = HangDeThi.cacDangMo(cac)
            if (dangMo.isNotEmpty()) {
                val h = ItemDeThiNhomBinding.inflate(lop, hop.khungDe, false)
                h.root.setBackgroundColor(ContextCompat.getColor(context, R.color.brand_soft))
                h.muiNhom.visibility = View.GONE
                h.tenNhom.text = "Đang mở trên tablet"
                h.demNhom.text = "${dangMo.size} đề"
                hop.khungDe.addView(h.root)
                dangMo.forEach { dongDe(it, tenDayDu = true, sau = false) }
            }
            nhom.forEach { n ->
                val h = ItemDeThiNhomBinding.inflate(lop, hop.khungDe, false)
                val dangMoNhom = mo[n.ky] == true
                h.muiNhom.text = if (dangMoNhom) "▼" else "▶"
                h.tenNhom.text = n.ten
                h.demNhom.text = HangDeThi.demNhom(n)
                h.root.setOnClickListener {
                    mo[n.ky] = !dangMoNhom
                    ve()
                }
                hop.khungDe.addView(h.root)
                if (dangMoNhom) n.cac.forEach { dongDe(it, tenDayDu = false, sau = true) }
            }
        }

        ve()
        dlg = MaterialAlertDialogBuilder(context)
            .setTitle(tieuDe)
            .setView(hop.root)
            .setNegativeButton(R.string.huy, null)
            .show()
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

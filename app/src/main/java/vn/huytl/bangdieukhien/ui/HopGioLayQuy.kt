package vn.huytl.bangdieukhien.ui

import android.app.TimePickerDialog
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import vn.huytl.bangdieukhien.R
import vn.huytl.bangdieukhien.data.GioDiHoc
import vn.huytl.bangdieukhien.data.GioLayQuy
import vn.huytl.bangdieukhien.data.KhungQuy

/**
 * Hop "Giờ lấy quỹ" (anh Huy chon mau 1 ngay 28/12/2026): cong tac cho Le Hoa tu lay, hai hang
 * "Từ", "Tới", moi hang chon thu va gio. Bam Luu moi gui mot lan, nhu [HopGioDiHoc].
 */
object HopGioLayQuy {

    fun mo(context: Context, dangCo: KhungQuy, luu: (KhungQuy) -> Unit) {
        var k = dangCo
        val dp = context.resources.displayMetrics.density
        fun Int.dp() = (this * dp).toInt()

        val than = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24.dp(), 0, 20.dp(), 4.dp())
        }
        val mauChu = MaterialColors.getColor(than, androidx.appcompat.R.attr.colorPrimary)
        val mauVien = MaterialColors.getColor(than, com.google.android.material.R.attr.colorOutlineVariant)

        fun chuNho(chu: String) = TextView(context).apply {
            text = chu
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium)
            setTextColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant))
        }

        fun o() = TextView(context).apply {
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium)
            setTextColor(mauChu)
            gravity = Gravity.CENTER
            setPadding(12.dp(), 8.dp(), 12.dp(), 8.dp())
            background = GradientDrawable().apply {
                cornerRadius = 10f * dp
                setStroke(1.dp().coerceAtLeast(1), mauVien)
            }
        }

        than.addView(chuNho(
            "Lê Hòa tự lấy phút từ quỹ trong khoảng này, lặp lại mỗi tuần. " +
                "Ngoài khoảng này Ba Huy vẫn cấp được bằng nút Cấp từ quỹ."
        ))

        val cong = MaterialSwitch(context).apply {
            text = "Cho Lê Hòa tự lấy"
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyLarge)
        }
        than.addView(cong, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 8.dp() })

        val tuThu = o()
        val tu = o()
        val toiThu = o()
        val toi = o()
        val dai = chuNho("")
        val cacHang = listOf(Triple("Từ", tuThu, tu), Triple("Tới", toiThu, toi)).map { (nhan, thu, gio) ->
            LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 6.dp(), 0, 6.dp())
                addView(TextView(context).apply {
                    text = nhan
                    setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyLarge)
                }, LinearLayout.LayoutParams(44.dp(), LinearLayout.LayoutParams.WRAP_CONTENT))
                addView(thu, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.3f)
                    .apply { marginEnd = 10.dp() })
                addView(gio, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            }.also { than.addView(it) }
        }
        than.addView(dai)

        fun ve() {
            cong.isChecked = k.bat
            tuThu.text = GioDiHoc.tenThu(k.tuThu)
            tu.text = Dinh.gio(k.tu)
            toiThu.text = GioDiHoc.tenThu(k.toiThu)
            toi.text = Dinh.gio(k.toi)
            dai.text = GioLayQuy.moTaDai(k)
            (cacHang + dai).forEach { it.alpha = if (k.bat) 1f else 0.35f }
            listOf(tuThu, tu, toiThu, toi).forEach { it.isEnabled = k.bat }
        }
        cong.setOnCheckedChangeListener { _, bat ->
            if (k.bat != bat) {
                k = k.copy(bat = bat)
                ve()
            }
        }
        tuThu.setOnClickListener { hoiThu(context, k.tuThu) { k = k.copy(tuThu = it); ve() } }
        toiThu.setOnClickListener { hoiThu(context, k.toiThu) { k = k.copy(toiThu = it); ve() } }
        tu.setOnClickListener { hoiGio(context, k.tu) { k = k.copy(tu = it); ve() } }
        toi.setOnClickListener { hoiGio(context, k.toi) { k = k.copy(toi = it); ve() } }
        ve()

        val hop = MaterialAlertDialogBuilder(context)
            .setTitle("Giờ lấy quỹ")
            .setView(ScrollView(context).apply { addView(than) })
            .setNegativeButton(R.string.huy, null)
            .setPositiveButton("Lưu", null)
            .show()
        // Nut Luu tu xet roi moi dong hop, nhu [HopGioDiHoc]: sai thi giu hop de sua.
        hop.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            if (!GioLayQuy.hopLe(k)) {
                Dinh.noi(context, "Lúc kết thúc phải khác lúc bắt đầu.")
                return@setOnClickListener
            }
            hop.dismiss()
            if (k != dangCo) luu(k)
        }
    }

    private fun hoiThu(context: Context, dangLa: Int, xong: (Int) -> Unit) {
        val cac = GioLayQuy.THU_TU
        MaterialAlertDialogBuilder(context)
            .setSingleChoiceItems(cac.map { GioDiHoc.tenThu(it) }.toTypedArray(), cac.indexOf(dangLa)) { d, i ->
                d.dismiss()
                xong(cac[i])
            }
            .setNegativeButton(R.string.huy, null)
            .show()
    }

    private fun hoiGio(context: Context, dangLa: Int, xong: (Int) -> Unit) {
        TimePickerDialog(
            context,
            { _, gio, phut -> xong(gio * 60 + phut) },
            dangLa / 60, dangLa % 60, true
        ).show()
    }
}

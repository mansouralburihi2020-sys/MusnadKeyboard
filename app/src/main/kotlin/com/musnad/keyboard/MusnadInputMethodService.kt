package com.musnad.keyboard

import android.graphics.Color
import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class MusnadInputMethodService : InputMethodService() {

    private var isMusnadMode = false
    private var musnadTypeface: Typeface? = null

    private val rows = listOf(
        listOf(
            KeySpec("ض", "𐩳"), KeySpec("ص", "𐩮"), KeySpec("ث", "𐩻"),
            KeySpec("ق", "𐩤"), KeySpec("ف", "𐩰"), KeySpec("غ", "𐩶"),
            KeySpec("ع", "𐩲"), KeySpec("هـ", "𐩠"), KeySpec("خ", "𐩭"),
            KeySpec("ح", "𐩢"), KeySpec("ج", "𐩴")
        ),
        listOf(
            KeySpec("ش", "𐩦"), KeySpec("س", "𐩪", "𐩯"), KeySpec("ي", "𐩺"),
            KeySpec("ب", "𐩨"), KeySpec("ل", "𐩡"), KeySpec("ا", "𐩱"),
            KeySpec("ت", "𐩩"), KeySpec("ن", "𐩬"), KeySpec("م", "𐩣"),
            KeySpec("ك", "𐩫"), KeySpec("ط", "𐩷")
        ),
        listOf(
            KeySpec("ذ", "𐩹"), KeySpec("د", "𐩵"), KeySpec("ز", "𐩸"),
            KeySpec("ر", "𐩧"), KeySpec("و", "𐩥"), KeySpec("ة", "𐩠"),
            KeySpec("ى", "𐩺"), KeySpec("ظ", "𐩼")
        )
    )

    override fun onCreateInputView(): View {
        musnadTypeface = runCatching {
            Typeface.createFromAsset(assets, "fonts/NotoSansOldSouthArabian-Regular.ttf")
        }.getOrNull()

        val root = layoutInflater.inflate(R.layout.keyboard_view, null)
        val toggleBtn = root.findViewById<Button>(R.id.btnModeToggle)
        val sepBtn = root.findViewById<Button>(R.id.btnSeparator)
        val container = root.findViewById<LinearLayout>(R.id.keysContainer)

        toggleBtn.setOnClickListener {
            isMusnadMode = !isMusnadMode
            toggleBtn.text = if (isMusnadMode) "الوضع: مسند" else "الوضع: عربي"
        }

        sepBtn.setOnClickListener {
            currentInputConnection?.commitText("𐩽", 1)
        }

        rows.forEach { rowKeys ->
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            rowKeys.forEach { spec ->
                val btn = Button(this).apply {
                    text = buildDualLabel(spec)
                    setBackgroundColor(Color.parseColor("#1E242B"))
                    setPadding(2, 10, 2, 10)
                    minWidth = 0
                    minimumWidth = 0
                    layoutParams = LinearLayout.LayoutParams(0, 118, 1f).apply {
                        setMargins(3, 3, 3, 3)
                    }
                    setOnClickListener {
                        val out = if (isMusnadMode) spec.musnad else spec.arabic
                        currentInputConnection?.commitText(out, 1)
                    }
                    if (spec.longPressMusnad != null) {
                        setOnLongClickListener {
                            currentInputConnection?.commitText(spec.longPressMusnad, 1)
                            true
                        }
                    }
                }
                rowLayout.addView(btn)
            }

            container.addView(rowLayout)
        }

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val spaceBtn = Button(this).apply {
            text = "مسافة"
            setBackgroundColor(Color.parseColor("#2B3440"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, 108, 4f).apply { setMargins(3, 4, 3, 3) }
            setOnClickListener { currentInputConnection?.commitText(" ", 1) }
        }

        val delBtn = Button(this).apply {
            text = "⌫"
            setBackgroundColor(Color.parseColor("#2B3440"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, 108, 1f).apply { setMargins(3, 4, 3, 3) }
            setOnClickListener { currentInputConnection?.deleteSurroundingText(1, 0) }
        }

        val enterBtn = Button(this).apply {
            text = "↵"
            setBackgroundColor(Color.parseColor("#1F6FEB"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, 108, 1f).apply { setMargins(3, 4, 3, 3) }
            setOnClickListener {
                val ic = currentInputConnection ?: return@setOnClickListener
                val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: 0
                if (action != 0) ic.performEditorAction(action) else ic.commitText("\n", 1)
            }
        }

        bottomRow.addView(delBtn)
        bottomRow.addView(spaceBtn)
        bottomRow.addView(enterBtn)
        container.addView(bottomRow)

        return root
    }

    private fun buildDualLabel(spec: KeySpec): SpannableString {
        val combined = "${spec.arabic}\n${spec.musnad}"
        return SpannableString(combined).apply {
            setSpan(ForegroundColorSpan(Color.WHITE), 0, spec.arabic.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            val start = spec.arabic.length + 1
            setSpan(ForegroundColorSpan(Color.parseColor("#F4C95D")), start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            setSpan(RelativeSizeSpan(0.85f), start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    data class KeySpec(
        val arabic: String,
        val musnad: String,
        val longPressMusnad: String? = null
    )
}

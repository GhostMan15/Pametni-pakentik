package org.example.project

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.recyclerview.widget.RecyclerView
import androidx.core.text.bold
import androidx.core.text.buildSpannedString
import androidx.core.text.color
import androidx.core.text.scale

class PaketnikAdapter(
    private val naslovi: Array<String>,
    private val izbrani: MutableList<Boolean>
) : RecyclerView.Adapter<PaketnikAdapter.Vrstica>() {

    class Vrstica(val polje: CheckBox) : RecyclerView.ViewHolder(polje)

    override fun getItemCount(): Int = naslovi.size

    // ustvari vrstico s potrditvenim poljem
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vrstica {
        val polje = CheckBox(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            val dp = resources.displayMetrics.density
            minHeight = (64 * dp).toInt()
            setPaddingRelative((8 * dp).toInt(), 0, (8 * dp).toInt(), 0)
            textSize = 15f
            setTextColor(Color.WHITE)
            buttonTintList = ColorStateList.valueOf(Color.rgb(6, 182, 212))
        }
        return Vrstica(polje)
    }

    override fun onBindViewHolder(holder: Vrstica, position: Int) {
        val polje = holder.polje

        // odstrani prejsnji dogodek pred ponovno uporabo vrstice
        polje.setOnCheckedChangeListener(null)
        // oblikovanje imena kraja in naslova
        val naslov = naslovi[position]

        polje.text = buildSpannedString {
            bold {
                append(naslov.substringBefore('\n'))
            }

            if ('\n' in naslov) {
                append('\n')

                color(Color.rgb(203, 213, 225)) {
                    scale(0.9f) {
                        append(naslov.substringAfter('\n'))
                    }
                }
            }
        }
        polje.isChecked = izbrani[position]

        // ob kliku shrani izbiro za trenutni naslov
        polje.setOnCheckedChangeListener { _, oznaceno ->
            val indeks = holder.bindingAdapterPosition
            if (indeks != RecyclerView.NO_POSITION) {
                izbrani[indeks] = oznaceno
            }
        }
    }
}

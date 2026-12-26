package org.example.project

import kotlin.math.hypot
import kotlin.math.round

// izmisljeni podatki za preizkus brez povezave
object TestniPodatki : VirPoti {
    // celje velenje zalec po vrstnem redu v seznamu paketnikov
    val primer = listOf(8, 117, 122)

    private val razdalje = arrayOf(
        doubleArrayOf(0.0, 1000.0, 2200.0),
        doubleArrayOf(1800.0, 0.0, 1200.0),
        doubleArrayOf(1300.0, 2000.0, 0.0)
    )
    private val casi = arrayOf(
        doubleArrayOf(0.0, 180.0, 90.0),
        doubleArrayOf(90.0, 0.0, 150.0),
        doubleArrayOf(180.0, 100.0, 0.0)
    )

    // umetna mreza za preizkus drugih kombinacij
    internal fun x(id: Int) = (id * 37 % 127).toDouble() / 126
    internal fun y(id: Int) = (id * 71 % 127).toDouble() / 126

    override fun zaIzbor(idji: List<Int>): MatrikiPoti {
        require(idji.all { it in 0..125 }) { "Preveri testni seznam paketnikov." }
        val n = idji.size
        val metri = Array(n) { DoubleArray(n) }
        val sekunde = Array(n) { DoubleArray(n) }
        for ((i, od) in idji.withIndex()) {
            for ((j, cilj) in idji.withIndex()) {
                if (od == cilj) continue
                val a = primer.indexOf(od)
                val b = primer.indexOf(cilj)
                if (a >= 0 && b >= 0) {
                    metri[i][j] = razdalje[a][b]
                    sekunde[i][j] = casi[a][b]
                } else {
                    val dolzina = hypot(x(od) - x(cilj), y(od) - y(cilj))
                    metri[i][j] = round(300 + 12000 * dolzina + (od * 43 + cilj * 17) % 400)
                    sekunde[i][j] = round(metri[i][j] / 13 + (od * 13 + cilj * 31) % 180)
                }
            }
        }
        return MatrikiPoti(idji.toList(), metri, sekunde)
    }
}

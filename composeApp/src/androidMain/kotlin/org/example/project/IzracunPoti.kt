package org.example.project

import tsp.GA
import tsp.TSP

// vrstni red vrstic in stolpcev je enak vrstnemu redu idjev
data class MatrikiPoti(
    val idji: List<Int>,
    val metri: Array<DoubleArray>,
    val sekunde: Array<DoubleArray>
)

// clan dva vrne samo vrstice in stolpce izbranih paketnikov
fun interface VirPoti {
    fun zaIzbor(idji: List<Int>): MatrikiPoti
}

data class RezultatPoti(
    val vrstniRed: List<Int>,
    val metri: Double,
    val sekunde: Double
)

// preveri obe smeri za vse izbrane postanke
private fun preveriMatriko(matrika: Array<DoubleArray>, n: Int, ime: String) {
    require(matrika.size == n && matrika.all { it.size == n }) {
        "Napačna velikost matrike za $ime."
    }
    matrika.forEachIndexed { i, vrstica ->
        require(vrstica[i] == 0.0 && vrstica.all { it.isFinite() && it >= 0.0 }) {
            "Neveljavna vrednost v matriki za $ime v vrstici ${i + 1}."
        }
    }
}

internal fun izracunajPot(
    idji: List<Int>,
    nastavitve: NastavitvePoti,
    vir: VirPoti,
    preveriPreklic: () -> Unit = {},
    obIzboljsavi: (RezultatPoti) -> Unit = {}
): RezultatPoti {
    val n = idji.size
    require(n >= 2) { "Izberi vsaj dva paketnika." }
    require(idji.distinct().size == n && idji.all { it >= 0 }) {
        "Preveri oznake izbranih paketnikov."
    }
    preveriPreklic()
    val podatki = vir.zaIzbor(idji)
    require(podatki.idji == idji) { "Vrstni red matrik se ne ujema z izbranimi paketniki." }
    preveriMatriko(podatki.metri, n, "razdaljo")
    preveriMatriko(podatki.sekunde, n, "čas")

    // obe vsoti izracunamo za isti krog z vrnitvijo
    fun sestej(pot: IntArray): RezultatPoti {
        check(pot.size == n + 1 && pot.first() == 0 && pot.last() == 0 &&
            pot.all { it in 0 until n } && pot.toSet().size == n) {
            "Algoritem je vrnil neveljaven vrstni red."
        }
        var metri = 0.0
        var sekunde = 0.0
        for (i in 1 until pot.size) {
            val od = pot[i - 1]
            val doId = pot[i]
            metri += podatki.metri[od][doId]
            sekunde += podatki.sekunde[od][doId]
        }
        return RezultatPoti(pot.map { idji[it] }, metri, sekunde)
    }

    // pri dveh postankih obstaja samo en krog
    if (n == 2) return sestej(intArrayOf(0, 1, 0)).also(obIzboljsavi)

    val utezi = when (nastavitve.merilo) {
        MeriloPoti.RAZDALJA -> podatki.metri
        MeriloPoti.CAS -> podatki.sekunde
    }
    val populacija = nastavitve.populacija
    val maxFes = 1000 * n
    require(populacija in 3..maxFes) { "Za ta izbor nastavi populacijo med 3 in $maxFes." }
    require(nastavitve.krizanje in 0.0..1.0 && nastavitve.mutacija in 0.0..1.0) {
        "Verjetnosti morata biti med 0 in 1."
    }

    // algoritem vedno ovrednoti celo generacijo
    val meja = maxFes - maxFes % populacija
    val problem = object : TSP(utezi, meja) {
        override fun evaluate(tour: TSP.Tour) {
            if (getNumberOfEvaluations() % 128 == 0) preveriPreklic()
            super.evaluate(tour)
        }
    }
    val ga = GA(populacija, nastavitve.krizanje, nastavitve.mutacija)
    val najboljsa = ga.execute(problem) { pot ->
        obIzboljsavi(sestej(problem.getVisitOrder(pot)))
    }
    return sestej(problem.getVisitOrder(najboljsa))
}

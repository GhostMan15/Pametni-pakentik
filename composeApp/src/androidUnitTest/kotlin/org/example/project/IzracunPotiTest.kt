package org.example.project

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import tsp.RandomUtils

class IzracunPotiTest {
    private val n = NastavitvePoti()
    private val abc = TestniPodatki.primer

    @Test
    fun najkrajsaPotIzPlana() {
        RandomUtils.setSeed(123L)
        val r = izracunajPot(abc, n, TestniPodatki)
        assertEquals(listOf(8, 117, 122, 8), r.vrstniRed)
        assertEquals(3500.0, r.metri)
        assertEquals(510.0, r.sekunde)
        assertEquals("3,5 km", zapisRazdalje(r.metri))
        assertEquals("8 min 30 s", zapisCasa(r.sekunde))
    }

    @Test
    fun najhitrejsaPotIzPlana() {
        RandomUtils.setSeed(123L)
        val r = izracunajPot(abc, n.copy(merilo = MeriloPoti.CAS), TestniPodatki)
        assertEquals(listOf(8, 122, 117, 8), r.vrstniRed)
        assertEquals(6000.0, r.metri)
        assertEquals(280.0, r.sekunde)
        assertEquals("6 km", zapisRazdalje(r.metri))
        assertEquals("4 min 40 s", zapisCasa(r.sekunde))
    }

    @Test
    fun dveLokacijiObeSmeri() {
        val r = izracunajPot(listOf(8, 117), n, TestniPodatki)
        assertEquals(RezultatPoti(listOf(8, 117, 8), 2800.0, 270.0), r)
    }

    @Test
    fun preveriIzborInParametre() {
        assertFailsWith<IllegalArgumentException> { izracunajPot(emptyList(), n, TestniPodatki) }
        assertFailsWith<IllegalArgumentException> { izracunajPot(listOf(0), n, TestniPodatki) }
        assertFailsWith<IllegalArgumentException> { izracunajPot(listOf(4, 4), n, TestniPodatki) }
        assertFailsWith<IllegalArgumentException> { izracunajPot(abc, n.copy(populacija = 2), TestniPodatki) }
        assertFailsWith<IllegalArgumentException> { izracunajPot(abc, n.copy(mutacija = 1.1), TestniPodatki) }
        assertFailsWith<IllegalArgumentException> { izracunajPot(abc, n.copy(krizanje = -0.1), TestniPodatki) }
    }

    @Test
    fun napacniPodatki() {
        val zamenjani = VirPoti { TestniPodatki.zaIzbor(it.reversed()) }
        val napacni = VirPoti { idji ->
            TestniPodatki.zaIzbor(idji).also { it.metri[0][1] = Double.NaN }
        }
        assertFailsWith<IllegalArgumentException> { izracunajPot(abc, n, zamenjani) }
        assertFailsWith<IllegalArgumentException> { izracunajPot(abc, n, napacni) }
    }

    @Test
    fun izborPoIdjihInDrugacneNastavitve() {
        RandomUtils.setSeed(123L)
        val idji = listOf(117, 122, 8)
        val parametri = n.copy(populacija = 150, krizanje = 0.95, mutacija = 0.2)
        val r = izracunajPot(idji, parametri, TestniPodatki)
        assertEquals(RezultatPoti(listOf(117, 122, 8, 117), 3500.0, 510.0), r)
    }

    @Test
    fun vsiPaketnikiInSprotneIzboljsave() {
        val idji = (0..125).toList()
        val m = TestniPodatki.zaIzbor(idji)
        for (merilo in MeriloPoti.entries) {
            RandomUtils.setSeed(123L)
            val prikazani = mutableListOf<RezultatPoti>()
            val r = izracunajPot(idji, n.copy(merilo = merilo), TestniPodatki) { prikazani.add(it) }
            assertEquals(127, r.vrstniRed.size)
            assertEquals(0, r.vrstniRed.first())
            assertEquals(0, r.vrstniRed.last())
            assertEquals(idji, r.vrstniRed.dropLast(1).sorted())
            assertEquals(r, prikazani.last())
            assertTrue(prikazani.zipWithNext().all { (a, b) ->
                if (merilo == MeriloPoti.RAZDALJA) b.metri < a.metri else b.sekunde < a.sekunde
            })
            assertEquals(r.metri, r.vrstniRed.zipWithNext().sumOf { (a, b) -> m.metri[a][b] })
            assertEquals(r.sekunde, r.vrstniRed.zipWithNext().sumOf { (a, b) -> m.sekunde[a][b] })
        }
    }
}

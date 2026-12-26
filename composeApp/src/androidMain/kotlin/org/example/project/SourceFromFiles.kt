package org.example.project

import android.content.Context

// bere matriki iz mape assets
class VirIzDatotek(context: Context) : VirPoti {
    private fun readMatrix(context: Context, fileName: String) =
        context.assets.open(fileName).bufferedReader().use { it.readLines() }
            .map { line -> line.split(',').map(String::toDouble).toDoubleArray() }

    private val distances = readMatrix(context, "distance_m.csv")
    private val durations = readMatrix(context, "duration_s.csv")

    private fun select(matrix: List<DoubleArray>, ids: List<Int>) =
        Array(ids.size) { i -> DoubleArray(ids.size) { j -> matrix[ids[i]][ids[j]] } }

    override fun zaIzbor(idji: List<Int>) =
        MatrikiPoti(idji, select(distances, idji), select(durations, idji))
}
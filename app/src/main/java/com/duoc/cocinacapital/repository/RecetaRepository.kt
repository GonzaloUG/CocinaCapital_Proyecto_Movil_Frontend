package com.duoc.cocinacapital.repository

import com.duoc.cocinacapital.data.remote.MealApi
import com.duoc.cocinacapital.model.Receta

// Consumo de la API externa TheMealDB (no se mezcla con los microservicios propios)
interface RecetaRepository {
    suspend fun aleatoria(): Resultado<Receta?>
    suspend fun buscar(nombre: String): Resultado<List<Receta>>
}

class RecetaRepositoryImpl(private val api: MealApi) : RecetaRepository {

    override suspend fun aleatoria(): Resultado<Receta?> =
        llamarApi { api.aleatoria() }.map { r -> r.meals?.firstOrNull()?.let { aReceta(it) } }

    // TheMealDB responde {"meals": null} cuando no hay resultados
    override suspend fun buscar(nombre: String): Resultado<List<Receta>> =
        llamarApi { api.buscar(nombre.trim()) }.map { r -> r.meals.orEmpty().map { aReceta(it) } }

    companion object {
        // Convierte el objeto de TheMealDB (strMeal, strIngredient1..20, strMeasure1..20) en Receta
        fun aReceta(meal: Map<String, String?>): Receta {
            val ingredientes = (1..20).mapNotNull { i ->
                val ingrediente = meal["strIngredient$i"]?.trim().orEmpty()
                val medida = meal["strMeasure$i"]?.trim().orEmpty()
                when {
                    ingrediente.isEmpty() -> null
                    medida.isEmpty() -> ingrediente
                    else -> "$medida $ingrediente"
                }
            }
            return Receta(
                id = meal["idMeal"].orEmpty(),
                nombre = meal["strMeal"].orEmpty(),
                categoria = meal["strCategory"].orEmpty(),
                area = meal["strArea"].orEmpty(),
                instrucciones = meal["strInstructions"]?.trim().orEmpty(),
                imagenUrl = meal["strMealThumb"].orEmpty(),
                ingredientes = ingredientes
            )
        }
    }
}

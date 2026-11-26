package com.duoc.cocinacapital.repository

import com.duoc.cocinacapital.data.remote.MealApi
import com.duoc.cocinacapital.data.remote.dto.MealsResponse
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import retrofit2.Response

class RecetaRepositoryTest : StringSpec({

    // Fragmento real del formato de TheMealDB
    val meal = mapOf(
        "idMeal" to "52772",
        "strMeal" to "Teriyaki Chicken Casserole",
        "strCategory" to "Chicken",
        "strArea" to "Japanese",
        "strInstructions" to "  Preheat oven to 350° F.  ",
        "strMealThumb" to "https://www.themealdb.com/images/media/meals/wvpsxx1468256321.jpg",
        "strIngredient1" to "soy sauce",
        "strMeasure1" to "3/4 cup",
        "strIngredient2" to "water",
        "strMeasure2" to " ",
        "strIngredient3" to "",
        "strMeasure3" to null
    )

    "aReceta arma la receta con sus ingredientes y medidas" {
        val r = RecetaRepositoryImpl.aReceta(meal)
        r.nombre shouldBe "Teriyaki Chicken Casserole"
        r.area shouldBe "Japanese"
        r.instrucciones shouldBe "Preheat oven to 350° F."
        r.ingredientes shouldBe listOf("3/4 cup soy sauce", "water")
    }

    "aReceta tolera campos faltantes" {
        val r = RecetaRepositoryImpl.aReceta(emptyMap())
        r.nombre shouldBe ""
        r.ingredientes shouldBe emptyList()
    }

    "aleatoria devuelve la primera receta, o null si no llega ninguna" {
        val api = mockk<MealApi>()
        coEvery { api.aleatoria() } returnsMany listOf(
            Response.success(MealsResponse(listOf(meal))),
            Response.success(MealsResponse(null))
        )
        val repo = RecetaRepositoryImpl(api)

        (repo.aleatoria() as Resultado.Exito).datos?.id shouldBe "52772"
        repo.aleatoria() shouldBe Resultado.Exito(null)
    }

    "buscar limpia el texto y devuelve lista vacía cuando meals es null" {
        val api = mockk<MealApi>()
        coEvery { api.buscar("chicken") } returns Response.success(MealsResponse(listOf(meal, meal)))
        coEvery { api.buscar("xyz") } returns Response.success(MealsResponse(null))
        val repo = RecetaRepositoryImpl(api)

        (repo.buscar("  chicken ") as Resultado.Exito).datos.size shouldBe 2
        repo.buscar("xyz") shouldBe Resultado.Exito(emptyList())
        coVerify { api.buscar("chicken") }
    }
})

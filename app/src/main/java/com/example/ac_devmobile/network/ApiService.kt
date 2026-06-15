package com.example.ac_devmobile.network

import com.example.ac_devmobile.model.Avaliacao
import com.example.ac_devmobile.model.TreinoPersonalizado
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("api/avaliacoes")
    fun listarAvaliacoes(): Call<List<Avaliacao>>

    @POST("api/avaliacoes")
    fun salvarAvaliacao(@Body avaliacao: Avaliacao): Call<Avaliacao>

    @PUT("api/avaliacoes/{id}")
    fun atualizarAvaliacao(@Path("id") id: Long, @Body avaliacao: Avaliacao): Call<Avaliacao>

    @PUT("api/avaliacoes/{id}/treino")
    fun personalizarTreino(
        @Path("id") id: Long,
        @Body treino: TreinoPersonalizado
    ): Call<Avaliacao>

    @DELETE("api/avaliacoes/{id}")
    fun deletarAvaliacao(@Path("id") id: Long): Call<Void>
}

package com.example.ap4.api

import com.example.ap4.models.*
import retrofit2.http.*

interface ApiService {

    // --- AUTHENTIFICATION ---
    @POST("login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("logout")
    suspend fun logout(): SimpleResponse

    // --- PROFIL ---
    @GET("profil/{id}")
    suspend fun getProfil(@Path("id") id: Int): AuthResponse

    @POST("profil/{id}")
    suspend fun updateProfil(
        @Path("id") id: Int,
        @Body request: ProfileUpdateRequest
    ): AuthResponse

    // --- ÉVÉNEMENTS (Public) ---
    @GET("evenements")
    suspend fun getEvenements(): EvenementsResponse

    @GET("evenements/{id}")
    suspend fun getEvenementById(@Path("id") id: Int): EvenementDetailResponse

    @POST("evenements/inscrire/{id}")
    suspend fun inscrireEvenement(
        @Path("id") idEvenement: Int,
        @Body request: IdPersonneRequest
    ): SimpleResponse

    @POST("evenements/desinscrire/{id}")
    suspend fun desinscrireEvenement(
        @Path("id") idEvenement: Int,
        @Body request: IdPersonneRequest
    ): SimpleResponse

    // --- ÉVÉNEMENTS (Admin) ---
    @GET("admin/evenements")
    suspend fun getAdminEvenements(): EvenementsResponse

    @POST("admin/evenement/create")
    suspend fun createEvenement(@Body evenement: Evenement): SimpleResponse

    @POST("admin/evenement/update/{id}")
    suspend fun updateEvenement(@Path("id") id: Int, @Body evenement: Evenement): SimpleResponse

    @POST("admin/evenement/delete/{id}")
    suspend fun deleteEvenement(@Path("id") id: Int): SimpleResponse

    // --- BOUTIQUE (Admin) ---
    @GET("admin/produits")
    suspend fun getAdminProduits(): ProduitsResponse

    @POST("admin/produit/create")
    suspend fun createProduit(@Body produit: Produit): SimpleResponse

    @POST("admin/produit/update/{id}")
    suspend fun updateProduit(@Path("id") id: Int, @Body produit: Produit): SimpleResponse

    @POST("admin/produit/delete/{id}")
    suspend fun deleteProduit(@Path("id") id: Int): SimpleResponse

    // --- COMMANDES (Admin) ---
    @GET("admin/commandes")
    suspend fun getAdminCommandes(): CommandesResponse

    @POST("admin/commande/update-statut/{id}")
    suspend fun updateStatutCommande(
        @Path("id") id: Int,
        @Body request: UpdateStatutRequest
    ): SimpleResponse

    @POST("admin/commande/delete/{id}")
    suspend fun deleteCommande(@Path("id") id: Int): SimpleResponse

    // --- BOUTIQUE (Public) ---
    @GET("produits")
    suspend fun getProduits(
        @Query("category") category: Int? = null,
        @Query("sort") sort: String? = null
    ): ProduitsResponse

    @GET("produits/{id}")
    suspend fun getProduitById(@Path("id") id: Int): ProduitDetailResponse

    // --- AUTRES ---
    @POST("panier/verifier")
    suspend fun verifierPanier(@Body request: PanierVerifierRequest): SimpleResponse

    @POST("commande")
    suspend fun commander(@Body request: CommandeRequest): SimpleResponse

    @GET("home")
    suspend fun getHome(): HomeResponse
}

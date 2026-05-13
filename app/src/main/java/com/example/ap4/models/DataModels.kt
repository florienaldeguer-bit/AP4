package com.example.ap4.models

import com.google.gson.annotations.SerializedName

// --- UTILISATEUR & AUTH ---
data class User(
    val id: Int,
    val nom: String,
    val prenom: String,
    val email: String,
    val role: String?
)

data class LoginRequest(val email: String, val motDePasse: String)
data class RegisterRequest(val nom: String, val prenom: String, val email: String, val motDePasse: String)
data class ProfileUpdateRequest(val nom: String, val prenom: String, val email: String, val motDePasse: String? = null)

data class AuthResponse(
    val success: Boolean,
    val message: String?,
    val user: User?,
    val token: String? = null
)

// --- ÉVÉNEMENTS ---
data class Evenement(
    @SerializedName("idEvenement") val id: Int,
    val titre: String,
    val description: String?,
    val typeEvenement: String,
    val lieu: String,
    val adresseLieu: String?,
    @SerializedName("dateEvt") val date: String,
    val heureDebut: String?,
    val heureFin: String?,
    val nbPlaces: Int?,
    val idCoach: Int?
)

data class EvenementsResponse(
    val success: Boolean,
    val message: String? = null,
    val evenements: List<Evenement>? = null
)

data class EvenementDetailResponse(
    val success: Boolean,
    val message: String? = null,
    val evenement: Evenement? = null
)

// --- BOUTIQUE ---
data class Produit(
    @SerializedName("idProduit") val id: Int,
    val nom: String,
    val description: String?,
    val prix: Double,
    val stock: Int,
    val idCategorieProduit: Int,
    val image: String?
)

data class ProduitsResponse(
    val success: Boolean,
    val message: String? = null,
    val produits: List<Produit>? = null
)

data class ProduitDetailResponse(
    val success: Boolean,
    val message: String? = null,
    val produit: Produit? = null
)

// --- PANIER & COMMANDE ---
data class PanierItemRequest(val idProduit: Int, val quantite: Int)
data class PanierVerifierRequest(val items: List<PanierItemRequest>)

data class CommandeRequest(
    val idPersonne: Int,
    val idProduit: Int,
    val quantite: Int,
    val prixUnitaire: Double
)

data class Commande(
    @SerializedName("idCommande") val id: Int,
    val idPersonne: Int,
    val dateCommande: String,
    val statut: String,
    val total: Double?,
    val nomClient: String?,
    val prenomClient: String?
)

data class CommandesResponse(
    val success: Boolean,
    val message: String? = null,
    val commandes: List<Commande>? = null
)

data class UpdateStatutRequest(val statut: String)

data class SimpleResponse(
    val success: Boolean,
    val message: String?
)

// --- HOME ---
data class HomeResponse(
    val success: Boolean,
    val message: String? = null,
    val evenements: List<Evenement>? = null,
    val produits: List<Produit>? = null
)

data class IdPersonneRequest(val idPersonne: Int)

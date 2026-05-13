package com.example.ap4.boutique

import com.example.ap4.models.Produit

object CartManager {
    private val items = mutableMapOf<Int, CartItem>()

    data class CartItem(val produit: Produit, var quantite: Int)

    fun addProduit(produit: Produit) {
        val existing = items[produit.id]
        if (existing != null) {
            existing.quantite++
        } else {
            items[produit.id] = CartItem(produit, 1)
        }
    }

    fun removeProduit(produitId: Int) {
        items.remove(produitId)
    }

    fun getItems(): List<CartItem> = items.values.toList()

    fun getTotal(): Double {
        return items.values.sumOf { it.produit.prix * it.quantite }
    }

    fun clear() {
        items.clear()
    }
}

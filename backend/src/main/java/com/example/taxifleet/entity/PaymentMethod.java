package com.example.taxifleet.entity;

/**
 * Mode de paiement d'une course (marché malgache :
 * espèces et Mobile Money dominent). Aucune transaction
 * externe n'est simulée — l'enregistrement est manuel.
 */
public enum PaymentMethod {
    /** Paiement en espèces au chauffeur. */
    ESPECES,
    /** Mobile Money (MVola, Orange Money, Airtel Money — voir opérateur). */
    MOBILE_MONEY,
    /** Carte bancaire. */
    CARTE_BANCAIRE,
    /** Virement bancaire. */
    VIREMENT,
    /** Autre mode (chèque, prépaiement entreprise…). */
    AUTRE
}

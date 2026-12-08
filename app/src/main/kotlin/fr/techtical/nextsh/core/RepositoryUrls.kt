// Copyright (c) 2026 Thibaud Maneval - Techtical (https://www.techtical.fr)
// SPDX-License-Identifier: MIT

package fr.techtical.nextsh.core

/**
 * URLs publiques du projet NextSH (dépôts, sites). Centralisées pour
 * permettre une mise à jour en un seul endroit le jour où le dépôt
 * GitHub serait déplacé.
 */
object RepositoryUrls {
    /**
     * Dépôt GitHub public. Le compte est `Hilen-Techtical`, pas `techtical` :
     * ce nom d organisation était déjà pris. Doit rester identique à l URL
     * des README et de `scripts/publish-release.sh`.
     */
    const val GITHUB = "https://github.com/Hilen-Techtical/NextSH"

    /**
     * Politique de confidentialité publique : le fichier `PRIVACY.md` à la
     * racine du dépôt public, branche `main`. Google Play exige ce lien dans
     * l application elle-même, en plus de celui de la fiche Play Console : les
     * deux doivent rester identiques.
     */
    const val PRIVACY_POLICY = "$GITHUB/blob/main/PRIVACY.md"
}

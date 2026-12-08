// Copyright (c) 2026 Thibaud Maneval - Techtical (https://www.techtical.fr)
// SPDX-License-Identifier: MIT

package fr.techtical.nextsh.ui.settings

import androidx.annotation.StringRes
import fr.techtical.nextsh.R
import fr.techtical.nextsh.core.RepositoryUrls

/**
 * Les liens externes de la section « À propos » des Paramètres. Chacun passe
 * par le même dialogue de confirmation, qui montre [url] en clair avant de la
 * confier au navigateur du système.
 *
 * Une valeur de cette énumération est gardée par `rememberSaveable` pendant
 * que le dialogue est ouvert : elle ne porte que des constantes publiques.
 *
 * @property url adresse exacte ouverte après confirmation.
 * @property bodyRes phrase du dialogue qui dit ce que l adresse représente.
 */
internal enum class AboutLink(val url: String, @StringRes val bodyRes: Int) {
    /** Le dépôt GitHub public, ouvert par un appui sur la carte « À propos ». */
    REPOSITORY(RepositoryUrls.GITHUB, R.string.dialog_open_repo_body),

    /** La politique de confidentialité, exigée dans l app par Google Play. */
    PRIVACY_POLICY(RepositoryUrls.PRIVACY_POLICY, R.string.dialog_open_privacy_body),
}

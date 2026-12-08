// Copyright (c) 2026 Thibaud Maneval - Techtical (https://www.techtical.fr)
// SPDX-License-Identifier: MIT

package fr.techtical.nextsh.desktop

import java.net.URI

/**
 * L'adresse [url] telle qu'elle peut être confiée au navigateur du système,
 * ou null si elle ne doit pas l'être. Garde-fou schéma : seules les URLs
 * `http` et `https` passent, ce qui bloque les schémas dangereux (`file:`,
 * `javascript:`, `shell:`, etc.) qui pourraient déclencher l'exécution de
 * ressources locales si une URL malicieuse était stockée dans une constante
 * (défense en profondeur). Une adresse illisible donne null elle aussi.
 */
internal fun externalLinkUri(url: String): URI? {
    val uri = runCatching { URI(url) }.getOrNull() ?: return null
    val scheme = uri.scheme?.lowercase()
    return if (scheme == "http" || scheme == "https") uri else null
}

/**
 * Ouvre [url] dans le navigateur système via `Desktop.browse`, si
 * [externalLinkUri] l'accepte. À n'appeler qu'après la confirmation de
 * l'utilisateur (`OpenLinkConfirmDialog`), qui lui montre l'adresse.
 *
 * Les exceptions AWT (Desktop non supporté, navigateur introuvable) sont
 * absorbées silencieusement : on ne dispose pas d'un canal de feedback
 * UI à ce niveau et l'utilisateur peut copier l'URL depuis le dialog.
 */
internal fun openExternalLink(url: String) {
    val uri = externalLinkUri(url) ?: return
    runCatching { java.awt.Desktop.getDesktop().browse(uri) }
}

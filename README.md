# Yellow-English-

Prototype Android 0.1 pour travailler la compréhension orale sur smartphone. Android 10 ou plus récent. L'application fonctionne sans accès à Internet. Chaque service de streaming reste dans son propre lecteur.

## Essayer sur téléphone

1. Choisir Netflix, Prime Video ou YouTube. Autoriser les notifications dans le menu spécial d’accès aux notifications et l’affichage par-dessus les autres applis. L’accès aux notifications est large. Le service utilise uniquement la liste des sessions multimédias, sans traiter le texte des notifications. Les deux autorisations se révoquent dans les paramètres Android.
2. Appuyer sur « Activer la bulle », démarrer une vidéo en VO et attendre une vingtaine de secondes. Toucher YE pour déplier, faire glisser YE pour déplacer et toucher × pour fermer.
3. Essayer la pause, le retour de cinq secondes, puis × 3. Vérifier à l’oreille le retour et la vitesse. Revenir dans Yellow English et copier le bilan. Indiquer séparément si la bulle était visible et si le lecteur a réellement exécuté les commandes.
4. Si le lecteur refuse les commandes ou cache la bulle, tester le mode Local avec une vidéo MP4 compatible. Ce mode ne demande aucun accès spécial.

## Sous-titres

Importer les textes anglais et éventuellement français de la même version de l’épisode avant de lancer la lecture. Formats SRT et WebVTT simples en UTF-8, 2 Mo maximum par fichier. Les repères anglais délimitent les boucles. Hors réplique, le lecteur utilise les cinq dernières secondes. Les boutons EN et FR révèlent le texte pendant quelques secondes. Les boutons de décalage déplacent les deux pistes de 500 ms. Un décalage positif retarde le texte. Une boucle terminée laisse la vidéo continuer. Stop annule les répétitions suivantes.

Les pistes restent en mémoire par lecteur jusqu’au remplacement, à la suppression ou à l’arrêt du processus. Les changer à chaque épisode. Aucune extraction automatique de dialogues, traduction automatique ou capture de flux. Les commandes et la position dépendent des sessions Android publiées par les autres applications. La compatibilité avec chacune doit être vérifiée sur appareil.

## Compiler

Sous Linux avec JDK 17, zip, Android SDK 35 et build-tools 35.0.0, définir ANDROID_HOME puis lancer `bash build.sh`. Le script compile les sources, exécute les tests de texte et de chronométrage et vérifie la signature de l’APK dans build/. Pour une clé existante, renseigner KEYSTORE et KS_PASS avec une clé unique dont le mot de passe est celui du magasin. Ne jamais publier de clé privée.

Les builds temporaires utilisent une clé de test générée localement. Un nouvel environnement de compilation produit une signature différente, ce qui peut nécessiter la désinstallation du prototype précédent. Utiliser une clé pérenne avant une distribution stable.

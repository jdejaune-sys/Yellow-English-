# Yellow English 0.2

Application Android 10+ sans autorisation déclarée. La version 0.2 retire le service d’accès aux notifications et la superposition de la version 0.1. Elle ne pilote aucune autre application et ne capture aucun flux.

## Netflix, Prime Video et YouTube

Choisir le service et importer les sous-titres anglais, éventuellement français, de la même version de l’épisode (SRT ou VTT simple UTF-8, 2 Mo maximum). Ouvrir le lecteur officiel pour regarder la vidéo. Revenir ici, saisir le temps écoulé en mm:ss ou h:mm:ss et toucher Caler, puis Voir anglais ou Voir français. Utiliser le chrono facultatif en écran partagé si le lecteur le permet. Il avance à vitesse normale, indépendamment de la lecture. Le recaler après toute pause ou publicité.

## Vidéos locales

Dans Local, importer éventuellement les sous-titres, puis choisir une vidéo compatible. Les repères anglais délimitent les boucles. Hors réplique, les cinq dernières secondes sont rejouées. Utiliser les boutons EN et FR pour révéler les textes, et YE pour réduire le panneau. Les fichiers de sous-titres sont temporaires. Les remplacer à chaque changement d’épisode.

## Compiler

Sous Linux avec JDK 17, zip, Android SDK 35 et build-tools 35.0.0, définir ANDROID_HOME puis lancer `bash build.sh`. Le script compile les sources, exécute les tests de texte et de chronométrage et vérifie la signature de l’APK dans build/. Pour une clé existante, renseigner KEYSTORE et KS_PASS avec une clé unique dont le mot de passe est celui du magasin. Ne jamais publier de clé privée.

Les builds temporaires utilisent une clé de test générée localement. Un nouvel environnement de compilation produit une signature différente, ce qui peut nécessiter la désinstallation du prototype précédent. Utiliser une clé pérenne avant une distribution stable.

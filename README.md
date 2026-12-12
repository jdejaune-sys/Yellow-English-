# Yellow English 0.3

Android 10+. Le panneau flottant est facultatif. Il utilise un service de premier plan démarré manuellement et le droit d’affichage par-dessus les autres applications. Aucun accès aux notifications des autres applications, à leur audio ou à leur image.

## Tester la superposition

Sélectionner un service et toucher « Tester la bulle ». Dans les paramètres Android, autoriser Yellow English à apparaître par-dessus les autres applications, puis revenir. Si nécessaire, toucher à nouveau le bouton. Le bouton jaune YE se déplace en le faisant glisser. Un appui ouvre le panneau. Le bouton × arrête la bulle. On peut aussi la fermer depuis Yellow English.

« Bulle YE + Netflix » (ou autre service) lance le panneau puis le lecteur. Si le test est concluant mais que le panneau disparaît uniquement dans le lecteur, celui-ci peut masquer la superposition. Le panneau peut rester visible sur les autres écrans, penser à le fermer après la séance.

Les boutons Départ, Pause et ±1 ou ±5 secondes modifient seulement le chrono. Anglais et Français révèlent les textes importés pendant sept secondes. Le lecteur local conserve les commandes de lecture et les boucles.

## Netflix, Prime Video et YouTube

Choisir le service et importer les sous-titres anglais, éventuellement français, de la même version de l’épisode (SRT ou VTT simple UTF-8, 2 Mo maximum). Ouvrir le lecteur officiel pour regarder la vidéo. Revenir ici, saisir le temps écoulé en mm:ss ou h:mm:ss et toucher Caler, puis Voir anglais ou Voir français. Utiliser le chrono facultatif en écran partagé si le lecteur le permet. Il avance à vitesse normale, indépendamment de la lecture. Le recaler après toute pause ou publicité.

## Vidéos locales

Dans Local, importer éventuellement les sous-titres, puis choisir une vidéo compatible. Les repères anglais délimitent les boucles. Hors réplique, les cinq dernières secondes sont rejouées. Utiliser les boutons EN et FR pour révéler les textes, et YE pour réduire le panneau. Les fichiers de sous-titres sont temporaires. Les remplacer à chaque changement d’épisode.

## Compiler

Sous Linux avec JDK 17, zip, Android SDK 35 et build-tools 35.0.0, définir ANDROID_HOME puis lancer `bash build.sh`. Le script compile les sources, exécute les tests de texte et de chronométrage et vérifie la signature de l’APK dans build/. Pour une clé existante, renseigner KEYSTORE et KS_PASS avec une clé unique dont le mot de passe est celui du magasin. Ne jamais publier de clé privée.

Les builds temporaires utilisent une clé de test générée localement. Un nouvel environnement de compilation produit une signature différente, ce qui peut nécessiter la désinstallation du prototype précédent. Utiliser une clé pérenne avant une distribution stable.

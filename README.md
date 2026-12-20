# Dominique

Widget Android 8+ et tableau de bord Jarvis en français.

## Installer le widget

Dans **Actions → Dominique**, ouvrir une compilation réussie et télécharger l’archive **Dominique** sous Artifacts. Extraire l’APK de test sur Android, l’installer, puis ouvrir Dominique. Saisir une ville, enregistrer et toucher **Ajouter le widget**. Si le lanceur ne propose rien, faire un appui long sur l’accueil et choisir Widgets.

La ligne météo actualise le relevé. Le rappel est une note locale sans alarme. La lecture de l’agenda est facultative. Les titres sont masqués par défaut. Les raccourcis Gmail et ChatGPT ouvrent les services externes sans lire les messages.

## Jarvis

Télécharger index.html et l’ouvrir dans Chrome. La synthèse vocale dépend du navigateur. Les recherches sont envoyées à Wikipédia et la météo à Open-Meteo (première ville correspondante). Le bouton ChatGPT ouvre une conversation séparée. Aucune clé API à renseigner.

## Compilation locale

JDK 17, SDK Android 35 et Gradle 8.9. À la racine, lancer `gradle assembleDebug`. Les APK de test issus de compilations indépendantes peuvent avoir des signatures différentes.

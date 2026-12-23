PALMER SECURITY — prototype local v0.1

CONTENU
- index.html : interface responsive et fonctions de démonstration.
- manifest.webmanifest + sw.js : base PWA installable après hébergement HTTPS.

IMPORTANT
Ce livrable est un prototype local, pas une application de cybersécurité complète ni un APK Android natif.
Les comptes et demandes d'approbation sont stockés uniquement dans le stockage local du navigateur de cet appareil. Ils ne sont pas synchronisés entre utilisateurs ou appareils et ne constituent pas un service d'authentification serveur sécurisé.
Le premier compte créé sur ce navigateur reçoit le rôle administrateur local. Ne publiez pas cette démo et n'y mettez pas de vraies données sensibles.
Le coffre-fort chiffre le fichier côté navigateur avec AES-GCM et PBKDF2 et télécharge un fichier .psafe. La démo ne fournit pas encore de fonction de déchiffrement/restauration.
Aucun scan antivirus, blocage des pirates, contrôle système des autres applications, surveillance réseau, SMS/email de récupération ou gestion distante d'appareils n'est implémenté.

INSTALLATION POUR TESTER SUR ANDROID
1. Décompresser le ZIP sur un ordinateur.
2. Pour installer comme PWA, héberger le contenu sur un site HTTPS (service worker requis), puis ouvrir l'adresse dans Chrome Android.
3. Dans Chrome, menu ⋮ > Installer l'application / Ajouter à l'écran d'accueil.

Pour un vrai produit multi-utilisateur et une APK distribuable, il faudra ensuite développer un backend sécurisé, l'authentification et la récupération vérifiée par e-mail/SMS, des tests de sécurité, ainsi que des modules Android natifs respectant les API Android.

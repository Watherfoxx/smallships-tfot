# Galion : pont, embarquement et artillerie

Le modèle Blockbench et sa texture sont conservés. Les ajouts utilisent les
dimensions communes de `GalleonDeck` pour leurs surfaces et leur rendu.

## Commandes

- Clic droit sur la roue : prendre la barre. Accroupissement : quitter la barre sur le pont arrière.
- Avancer contre une des quatre échelles : monter depuis l'eau. Sauter aide à prendre l'échelle ; accroupissement maintient la hauteur.
- Clic droit sur un canon installé : tirer uniquement ce canon. La hausse suit le regard (limitée), la direction horizontale reste celle de la bordée.
- Clic droit sur un canon avec un boulet dans la main principale : ajouter un boulet à la réserve commune.
- Chaque canon recharge pendant 50 ticks (2,5 secondes à 20 TPS). Les tirs du capitaine et des canonniers partagent ce délai et les mêmes munitions.

## Vérifications en jeu encore nécessaires

Aucune compilation ni exécution du jeu n'a été réalisée pour ce changement.

1. Afficher les hitboxes avec F3+B : la coque doit occuper environ 28,44 × 7,56 blocs, avec une enveloppe axiale qui change selon le cap. Vérifier à 0°, 45° et 90°.
2. Marcher, sprinter et sauter sur le pont à l'arrêt, puis pendant une translation et un virage. Monter et descendre les marches arrière et avant sans sauter. Les rambardes doivent arrêter le joueur hors des ouvertures d'embarquement.
3. Tomber d'un mât sur le pont ; vérifier l'atterrissage sans traverser. Tester à deux joueurs sur serveur dédié et rester immobile plus d'une minute pour vérifier l'absence d'expulsion pour vol.
4. Tester chaque échelle depuis l'eau, la pause accroupie et l'arrivée sur le pont. Quitter la barre sans être téléporté dans l'eau.
5. Installer plusieurs canons, charger puis cliquer alternativement sur les deux côtés. Un clic consomme un seul boulet, le délai est individuel, les projectiles partent du côté du canon et ignorent la coque qui les a tirés.
6. Tester clics derrière un bloc, hors portée, sur navire verrouillé et sans munitions : aucun tir. Tester le tir simultané de plusieurs joueurs et du capitaine.
7. Activer la version modifiée de Physics Mod et comparer le tangage. La grande AABB publique et la largeur de l'entité sont exposées ; seuls les sondages d'eau vanilla restent compacts. Les transformations visuelles propres à ce mod ne sont pas connues ici : leur synchronisation avec les pieds des joueurs doit être vérifiée avec sa version exacte.
8. Quitter le pont loin des quatre échelles et tomber dans la partie vide de la grande hitbox : la chute doit accélérer normalement, sans faux atterrissage ni remise à zéro de la vitesse verticale. Répéter à différentes altitudes et aux caps 0°, 45° et 90°, puis vérifier qu'une chute sur le pont reste arrêtée. Au contact d'une échelle, le ralentissement de descente reste intentionnel.

La largeur/longueur ci-dessus correspondent à l'export actuellement présent,
pas à l'ancien modèle procédural de 34 blocs.

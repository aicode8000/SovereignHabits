# 📅 [17/02/2026 19:09:28] NFR / Non-Functional Requirements — Option 1 (Nextcloud Tasks + CalDAV)

## 🧱 NFR-001 — Sécurité & Confidentialité

**Intent** : garantir que les tâches (contenu potentiellement sensible) restent protégées.

**Acceptance Criteria**

* Connexion au serveur Nextcloud uniquement via **TLS** (HTTPS) valide.
* Authentification via **mot de passe applicatif** Nextcloud (pas le mot de passe principal) quand disponible.
* Aucune donnée de tâche n’est envoyée à un service tiers (pas d’analytics non consenties).
* Les données restent dans Nextcloud + sur les appareils synchronisés.

**Notes**

* Si certificat auto-signé : procédure documentée pour installer la CA sur mobile (ou utiliser un certificat reconnu).

---

## 🧱 NFR-002 — Fiabilité de la Synchronisation

**Intent** : éviter pertes, duplications, incohérences.

**Acceptance Criteria**

* Taux de succès de synchro ≥ **99%** sur une semaine d’usage normal.
* Aucun doublon créé lors de 20 opérations de test (création/édition/completion).
* En cas d’échec de synchro : l’app mobile affiche un indicateur clair + possibilité de relancer.
* Conflits (si détectés) : l’utilisateur peut identifier la version la plus récente.

---

## 🧱 NFR-003 — Performance & Latence

**Intent** : interaction fluide, synchro “quasi instant”.

**Acceptance Criteria**

* Création d’une tâche sur PC visible sur mobile en **≤ 60s** (Wi‑Fi) et **≤ 120s** (4G) sur 10 essais.
* Ouverture de la vue “Inbox” sur web ≤ **2s** sur réseau domestique.
* Impact batterie mobile : pas de drain anormal (synchro configurée à une fréquence raisonnable).

---

## 🧱 NFR-004 — Disponibilité & Continuité de Service

**Intent** : rester fonctionnel même si Nextcloud est temporairement indisponible.

**Acceptance Criteria**

* Sur mobile : création/complétion de tâches possible **offline** (selon client) et synchronisation automatique au retour réseau.
* Si Nextcloud down : l’utilisateur peut au minimum consulter les tâches localement (si supporté) ou reçoit un message explicite.

---

## 🧱 NFR-005 — UX / Simplicité (Time-to-Capture)

**Intent** : capture rapide et friction minimale.

**Acceptance Criteria**

* Capture d’une tâche simple (titre + liste) en **≤ 10 secondes** sur mobile.
* Ajout d’une tâche avec échéance + rappel en **≤ 20 secondes**.
* “Inbox” comme liste par défaut (zéro réflexion).

---

## 🧱 NFR-006 — Notifications & Rappels

**Intent** : rappel fiable, configurable, non bruyant.

**Acceptance Criteria**

* Une tâche avec rappel déclenche une notification à l’heure attendue dans 10 tests.
* Support au minimum : rappel à heure fixe + rappel relatif (ex: 10 min avant).
* Paramètres de notification documentés (optimisation batterie Android, autorisations iOS).

---

## 🧱 NFR-007 — Interopérabilité (Standards)

**Intent** : éviter le lock-in et faciliter le changement d’outils.

**Acceptance Criteria**

* Tâches stockées et synchronisées via **CalDAV/VTODO**.
* Export possible (au moins via Nextcloud) sans format propriétaire.

---

## 🧱 NFR-008 — Maintenabilité & Supportabilité

**Intent** : diagnostiquer vite, documenter, réduire les tickets.

**Acceptance Criteria**

* Un guide “Onboarding 15 min” existe (PC + mobile) + check-list de validation.
* Un guide “Troubleshooting” existe (certificats, auth, latence, doublons, notifications).
* Un journal minimal d’événements de synchro est accessible via l’app cliente (si disponible) ou via logs Nextcloud.

---

## 🧱 NFR-009 — Sauvegarde & Restauration

**Intent** : aucune perte de données.

**Acceptance Criteria**

* Sauvegarde serveur : Nextcloud inclut dans la stratégie de backup existante (snapshot/rsync/etc.).
* Procédure de restauration : documentée et testée (restaurer une liste de tâches + vérifier la cohérence).

---

## 🧱 NFR-010 — Conformité (Entreprise / Hygiène)

**Intent** : être “clean” pour un usage pro.

**Acceptance Criteria**

* Pas de stockage de credentials en clair.
* Permissions minimales sur mobile.
* Politique de nommage des listes + règles d’usage publiées.

---

## ✅ Definition of Ready (DoR) — pour chaque Story

* Client mobile choisi (Android/iOS) + méthode CalDAV validée.
* URL CalDAV + mode d’auth (mot de passe applicatif) disponibles.
* Critères d’acceptation testables.

## ✅ Definition of Done (DoD) — pour chaque Story

* Tests réalisés (PC + mobile).
* Documentation mise à jour.
* Démonstration : créer → sync → rappel → compléter → sync.


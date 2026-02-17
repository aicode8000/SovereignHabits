# 📅 [17/02/2026 19:09:01] SAFe Backlog — Option 1 (Nextcloud Tasks + CalDAV)

## 🎯 Epic (Capabilité / Initiative)

**Digital Sovereignty Task System** — Mettre en place un système de tâches avec rappels, synchronisé via Nextcloud, utilisable sur **mobile** et **ordinateur**.

**Business Outcome (mesurable)**

* D’ici **2 semaines** : 100% des tâches “avec rappel” gérées via Nextcloud (création, complétion, récurrence).
* D’ici **2 semaines** : 0 perte de tâches (backup + synchro validée sur 2 appareils).
* D’ici **2 semaines** : temps de capture d’une tâche ≤ **10 secondes**.

**Success Metrics**

* % tâches créées dans Nextcloud vs autres canaux
* Taux de complétion hebdo
* Temps moyen de capture
* Nombre d’incidents de synchro / semaine

---

## 🧩 Feature (SAFe)

### **Feature F-001 — Gestion de tâches avec rappels, synchronisées Nextcloud, accessibles PC + mobile**

**Benefit Hypothesis**
Si les tâches avec rappels sont gérées via Nextcloud (web + mobile) avec synchro fiable (CalDAV), alors l’utilisateur peut capturer, suivre et compléter ses tâches partout sans dépendance à un service SaaS tiers.

**Scope (In)**

* Nextcloud **Tasks** (interface web PC)
* Synchronisation via **CalDAV**
* Application mobile de tâches connectée au CalDAV
* Rappels/notifications pour tâches et échéances
* Répétitions (quotidien/hebdo/mensuel)
* Process d’onboarding + vérification synchro

**Out of Scope (Now)**

* Statistiques avancées type streaks / heatmaps
* Multi-utilisateur/famille
* Plugin custom Nextcloud

**Acceptance Criteria (Feature)**

1. L’utilisateur peut créer une tâche avec : titre, due date, rappel, récurrence.
2. La tâche apparaît sous 60 secondes sur :

   * Nextcloud web (PC)
   * l’app mobile
3. La complétion sur un appareil se répercute sur l’autre.
4. Les rappels déclenchent une notification sur mobile.
5. Un guide d’installation et un protocole de test de synchro existent.

**Enablers / Dependencies**

* Nextcloud (app Tasks activée)
* CalDAV actif sur Nextcloud
* Client mobile CalDAV (Android/iOS selon device)

---

## 🗂️ Stories (découpage SAFe)

### Story S-001 — Activer et valider l’app Nextcloud Tasks (Web)

**En tant que** utilisateur
**Je veux** accéder à l’app Tasks dans Nextcloud Web
**Afin de** gérer et compléter mes tâches sur ordinateur.

**Acceptance Criteria**

* Tasks visible dans le menu Nextcloud
* Création/édition/suppression d’une tâche OK
* Une liste “Inbox” existe

**Definition of Done**

* Capture d’écran + note de config

---

### Story S-002 — Activer CalDAV et récupérer l’URL de synchro

**En tant que** utilisateur
**Je veux** disposer de l’URL CalDAV de Nextcloud
**Afin de** connecter un client mobile.

**Acceptance Criteria**

* URL CalDAV identifiée (endpoint) et testée
* Auth confirmée via mot de passe applicatif si dispo

**DoD**

* URL + méthode de connexion documentées

---

### Story S-003 — Choisir et configurer un client mobile compatible tâches + CalDAV

**En tant que** utilisateur
**Je veux** une app mobile qui lit/écrit les tâches CalDAV
**Afin de** créer et compléter mes tâches en mobilité.

**Acceptance Criteria**

* App installée
* Compte Nextcloud connecté
* Tâches visibles sur mobile

**DoD**

* Checklist d’installation (Android/iOS) publiée

---

### Story S-004 — Mettre en place les rappels/notifications côté mobile

**En tant que** utilisateur
**Je veux** recevoir des notifications de rappel
**Afin de** ne pas oublier les tâches avec échéance.

**Acceptance Criteria**

* Notification reçue pour une tâche test
* Rappels configurables (ex: 10 min avant, heure précise)

**DoD**

* Scénario de test “rappel” validé

---

### Story S-005 — Valider la synchro bidirectionnelle PC ↔ mobile

**En tant que** utilisateur
**Je veux** une synchro fiable
**Afin de** travailler sur PC et mobile sans incohérences.

**Acceptance Criteria**

* Création sur PC visible sur mobile
* Complétion sur mobile reflétée sur PC
* Latence < 60 secondes sur 5 tests

**DoD**

* Journal de tests + résultats

---

### Story S-006 — Configurer les tâches récurrentes (jour/hebdo/mois)

**En tant que** utilisateur
**Je veux** créer des tâches récurrentes
**Afin de** automatiser les routines.

**Acceptance Criteria**

* Quotidien : se recrée correctement
* Hebdo : jour fixe
* Mensuel : jour du mois

**DoD**

* 3 tâches récurrentes exemples + validation sur 1 cycle

---

### Story S-007 — Créer un modèle de listes (Inbox / Admin / Santé / Business)

**En tant que** utilisateur
**Je veux** des listes standardisées
**Afin de** capturer rapidement et trier.

**Acceptance Criteria**

* 4 listes créées
* Règles simples de tri définies

**DoD**

* Modèle de listes documenté

---

### Story S-008 — Rédiger un “Onboarding 15 minutes” + protocole de dépannage

**En tant que** utilisateur
**Je veux** un guide d’installation
**Afin de** reproduire la config et résoudre les soucis courants.

**Acceptance Criteria**

* Guide pas-à-pas (PC + mobile)
* Section “problèmes fréquents” (auth, certificats, latence)

**DoD**

* Guide final validé + version PDF exportable

---

## 🔁 PI Planning Mini (suggestion)

* **Iteration 1** : S-001 → S-005 (fonctionnel end-to-end)
* **Iteration 2** : S-006 → S-008 (récurrence + standardisation + doc)

## 🧪 Test Scenarios (E2E)

1. Créer “Payer facture” avec rappel 10 min avant, due date aujourd’hui → notif mobile reçue → cocher sur mobile → disparaît/complété sur web.
2. Créer tâche récurrente “Revue hebdo” chaque dimanche 18:00 → apparaît correctement après cycle.

## 🧱 Risks & Mitigations

* **Rappels** dépendants de l’app mobile → choisir une app réputée + tester.
* **Certificats TLS** auto-signés → prévoir la procédure d’ajout de CA sur mobile.
* **Latence CalDAV** → tester sur Wi‑Fi + 4G, ajuster fréquence de sync.


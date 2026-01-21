# Guide d'utilisation - api.http dans IntelliJ

## 🎯 Ordre de tests recommandé

### **Test 1: Vérifier la disponibilité**
Cliquez sur ▶️ à côté de:
```
### 1. Check room availability (Salle 1 - should be available)
GET http://localhost:8081/api/salles/disponible?id=1&date=2026-01-25&debut=14:00&fin=15:00
```
**Résultat attendu:** `true`

---

### **Test 2: Créer une première réservation**
Cliquez sur ▶️ à côté de:
```
### 2. Create a new reservation (should SUCCEED)
POST http://localhost:8081/api/reservations
```
**Résultat attendu:** Status `201 Created`

**💡 Observation:** Dans le terminal du **NotificationServer**, vous devriez voir un message JSON apparaître!

---

### **Test 3: Tester un conflit**
Cliquez sur ▶️ à côté de:
```
### 3. Create conflicting reservation (should FAIL - 409 CONFLICT)
POST http://localhost:8081/api/reservations
```
**Résultat attendu:** Status `409 Conflict` avec message "Salle not available"

**✅ Cela prouve que la gestion des conflits fonctionne!**

---

### **Test 4: Consulter les réservations d'Alice**
Cliquez sur ▶️ à côté de:
```
### 5. Get all reservations for user 'alice'
GET http://localhost:8081/api/reservations/user/alice
```
**Résultat attendu:** JSON avec liste de réservations
```json
[
  {
    "id": 1,
    "utilisateur": "alice",
    "salleId": 1,
    "date": "2026-01-21",
    "heureDebut": "09:00",
    "heureFin": "10:00"
  },
  ...
]
```

---

### **Test 5: Créer une autre réservation (différent créneau)**
Cliquez sur ▶️ à côté de:
```
### 4. Create another reservation (different time - should SUCCEED)
POST http://localhost:8081/api/reservations
```
**Résultat attendu:** Status `201 Created`

---

### **Test 6: Modifier une réservation**
Cliquez sur ▶️ à côté de:
```
### 7. Update/Modify reservation (change to different room)
PUT http://localhost:8081/api/reservations/1
```
**Résultat attendu:** Status `200 OK`

**💡 Observation:** Le NotificationServer envoie un message `UPDATE_RESERVATION`

---

### **Test 7: Annuler une réservation**
Cliquez sur ▶️ à côté de:
```
### 9. Cancel/Delete reservation
DELETE http://localhost:8081/api/reservations/3
```
**Résultat attendu:** Status `204 No Content`

---

### **Test 8: Voir toutes les réservations (Admin)**
Cliquez sur ▶️ à côté de:
```
### 10. Get all reservations (Admin)
GET http://localhost:8081/api/admin/reservations
```
**Résultat attendu:** JSON avec toutes les réservations de tous les utilisateurs

---

### **Test 9: Vérifier le WSDL SOAP**
Cliquez sur ▶️ à côté de:
```
### Get WSDL for Reservation Service
GET http://localhost:8080/soap/reservation?wsdl
```
**Résultat attendu:** XML du WSDL (définition du service SOAP)

---

## 🎨 Comprendre les résultats

### **Codes de succès:**
- ✅ **200 OK** - Opération réussie
- ✅ **201 Created** - Réservation créée
- ✅ **204 No Content** - Suppression réussie

### **Codes d'erreur:**
- ❌ **404 Not Found** - Ressource non trouvée
- ❌ **409 Conflict** - Conflit (salle déjà réservée)

### **Panneau de réponse IntelliJ:**
Quand vous cliquez sur ▶️, vous verrez:
1. **Status HTTP** (200, 201, 409, etc.)
2. **Headers** de la réponse
3. **Body** (JSON, XML, ou texte)
4. **Temps de réponse**

---

## 🔔 Observer les notifications en temps réel

### **Démarrer le client de notifications:**
Dans un nouveau terminal:
```bash
mvn exec:java -Dexec.mainClass="ma.ensias.salles.socket.rt.NotificationClient"
```

Vous verrez:
```
Connecting to NotificationServer on localhost:9101
[NOTIF] CONNECTED NotificationServer
```

### **Ensuite, depuis api.http:**
1. Créez une réservation (Test 2)
2. Regardez le terminal du NotificationClient
3. Vous verrez apparaître immédiatement:
```
[NOTIF] type=NEW_RESERVATION salle=1 date=2026-01-25 14:00-15:00 user=alice
```

---

## 🐛 Dépannage

### **Erreur: Connection refused**
➡️ Le serveur REST n'est pas démarré. Lancez:
```bash
mvn exec:java -Dexec.mainClass="ma.ensias.salles.ws.rest.RestServer"
```

### **Erreur: 500 Internal Server Error**
➡️ Problème de connexion à la base de données. Vérifiez:
1. MySQL est démarré
2. La base `reservation_salles` existe
3. Les identifiants dans `DBConnection.java` sont corrects

### **Pas de bouton ▶️ dans api.http**
➡️ IntelliJ HTTP Client n'est pas activé. Solutions:
1. File → Settings → Plugins → Chercher "HTTP Client" → Activer
2. OU clic-droit sur la requête → "Run"

---

## 📊 Scénario de démonstration complet

**Pour une démo impressionnante:**

1. **Démarrer tous les serveurs** (REST, SOAP, RMI, NotificationServer)
2. **Démarrer le NotificationClient** (pour voir les notifications)
3. **Dans api.http**, exécuter dans l'ordre:**
   - Test 1: Vérifier disponibilité → `true`
   - Test 2: Créer réservation → Notification apparaît!
   - Test 1 à nouveau: → `false` (plus disponible)
   - Test 3: Tenter conflit → Refusé (409)
   - Test 5: Consulter réservations → Liste affichée
   - Test 6: Modifier réservation → Notification UPDATE!
   - Test 7: Annuler → Notification CANCEL!

**Effet:** Vous démontrez:
✅ REST API fonctionnel
✅ Gestion des conflits
✅ Notifications temps réel
✅ CRUD complet (Create, Read, Update, Delete)

---

**Prêt à tester?** 🚀

Commencez par le **Test 1** (vérifier disponibilité) en cliquant sur le ▶️ vert dans IntelliJ!

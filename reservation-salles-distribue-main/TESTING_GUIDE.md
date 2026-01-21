# Guide de Test - Système de Réservation de Salles

## Étape 1: Configuration de la Base de Données

### 1.1 Installer MySQL
Si ce n'est pas déjà fait, installez MySQL Server.

### 1.2 Créer la base de données
```bash
# Se connecter à MySQL
mysql -u root -p

# Exécuter le script SQL
source C:/Users/Mara/IdeaProjects/reservation-salles-distribue-main/reservation-salles-distribue-main/schema.sql
```

**OU** copier-coller le contenu de `schema.sql` dans MySQL Workbench.

### 1.3 Vérifier la configuration
Ouvrir `src/main/java/ma/ensias/salles/db/DBConnection.java` et vérifier:
```java
private static final String USER = "root";
private static final String PASSWORD = "";  // Mettre votre mot de passe MySQL
```

## Étape 2: Démarrer les Serveurs

Ouvrir **4 terminaux séparés** dans le dossier du projet:

### Terminal 1 - Serveur REST (Port 8081)
```bash
cd reservation-salles-distribue-main
mvn clean compile
mvn exec:java -Dexec.mainClass="ma.ensias.salles.ws.rest.RestServer"
```
✅ Attendre: `Jersey app started on http://localhost:8081/api`

### Terminal 2 - Serveur SOAP (Port 8082)
```bash
cd reservation-salles-distribue-main
mvn exec:java -Dexec.mainClass="ma.ensias.salles.ws.soap.SoapServer"
```
✅ Attendre: `SOAP server started at http://localhost:8082`

### Terminal 3 - Serveur RMI (Port 1099)
```bash
cd reservation-salles-distribue-main
mvn exec:java -Dexec.mainClass="ma.ensias.salles.rmi.RmiServer"
```
✅ Attendre: `RMI Server ready`

### Terminal 4 - Serveur de Notifications (Port 9100)
```bash
cd reservation-salles-distribue-main
mvn exec:java -Dexec.mainClass="ma.ensias.salles.socket.rt.NotificationServerMain"
```
✅ Attendre: `NotificationServer started on port 9100`

## Étape 3: Tests REST API

### 3.1 Test avec curl (Ligne de commande)

#### a) Vérifier disponibilité d'une salle
```bash
curl "http://localhost:8081/api/salles/disponible?id=1&date=2026-01-25&debut=10:00&fin=11:00"
```
Résultat attendu: `true` ou `false`

#### b) Créer une réservation
```bash
curl -X POST http://localhost:8081/api/reservations \
  -H "Content-Type: application/json" \
  -d "{\"utilisateur\":\"test\",\"salleId\":1,\"date\":\"2026-01-25\",\"heureDebut\":\"10:00\",\"heureFin\":\"11:00\"}"
```
Résultat attendu: Status `201 Created`

#### c) Consulter les réservations d'un utilisateur
```bash
curl "http://localhost:8081/api/reservations/user/alice"
```
Résultat attendu: JSON avec liste de réservations

#### d) Modifier une réservation (id=1)
```bash
curl -X PUT http://localhost:8081/api/reservations/1 \
  -H "Content-Type: application/json" \
  -d "{\"salleId\":2,\"date\":\"2026-01-25\",\"heureDebut\":\"14:00\",\"heureFin\":\"15:00\"}"
```
Résultat attendu: Status `200 OK`

#### e) Annuler une réservation (id=1)
```bash
curl -X DELETE http://localhost:8081/api/reservations/1
```
Résultat attendu: Status `204 No Content`

### 3.2 Test avec le fichier api.http (IntelliJ/VS Code)

Le projet contient déjà `api.http`. Ouvrir ce fichier et cliquer sur "Run" à côté de chaque requête.

### 3.3 Test avec Postman

1. Importer les requêtes suivantes:
   - GET `http://localhost:8081/api/salles/disponible?id=1&date=2026-01-25&debut=10:00&fin=11:00`
   - POST `http://localhost:8081/api/reservations` avec body JSON
   - GET `http://localhost:8081/api/reservations/user/alice`
   - PUT `http://localhost:8081/api/reservations/1` avec body JSON
   - DELETE `http://localhost:8081/api/reservations/1`

## Étape 4: Test SOAP Web Service

### 4.1 Accéder au WSDL
Ouvrir dans le navigateur:
```
http://localhost:8082/soap/reservation?wsdl
http://localhost:8082/soap/user?wsdl
```

### 4.2 Tester avec SoapUI

1. Créer un nouveau projet SOAP
2. Initial WSDL: `http://localhost:8082/soap/reservation?wsdl`
3. Tester les méthodes:
   - `reserverSalle`
   - `mesReservations`
   - `modifierReservation`
   - `annulerReservation`

### 4.3 Exemple de requête SOAP (curl)
```bash
curl -X POST http://localhost:8082/soap/reservation \
  -H "Content-Type: text/xml" \
  -d '<?xml version="1.0"?>
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
  <soap:Body>
    <ns2:reserverSalle xmlns:ns2="http://soap.ws.salles.ensias.ma/">
      <salleId>1</salleId>
      <user>alice</user>
      <date>2026-01-25</date>
      <heureDebut>10:00</heureDebut>
      <heureFin>11:00</heureFin>
    </ns2:reserverSalle>
  </soap:Body>
</soap:Envelope>'
```

## Étape 5: Test RMI

### 5.1 Lancer le client RMI
```bash
cd reservation-salles-distribue-main
mvn exec:java -Dexec.mainClass="ma.ensias.salles.rmi.RmiClient"
```

Le client va:
1. Se connecter au serveur RMI
2. Faire une réservation
3. Récupérer les réservations
4. Afficher les résultats

## Étape 6: Test Notifications en Temps Réel

### 6.1 Démarrer un client de notification
```bash
cd reservation-salles-distribue-main
mvn exec:java -Dexec.mainClass="ma.ensias.salles.socket.rt.NotificationClient"
```
✅ Vous verrez: `Connected to NotificationServer`

### 6.2 Créer une réservation (dans un autre terminal)
```bash
curl -X POST http://localhost:8081/api/reservations \
  -H "Content-Type: application/json" \
  -d "{\"utilisateur\":\"bob\",\"salleId\":3,\"date\":\"2026-01-26\",\"heureDebut\":\"15:00\",\"heureFin\":\"16:00\"}"
```

### 6.3 Observer la notification
Dans le terminal du NotificationClient, vous verrez immédiatement:
```json
{
  "type": "NEW_RESERVATION",
  "salleId": 3,
  "date": "2026-01-26",
  "debut": "15:00",
  "fin": "16:00",
  "utilisateur": "bob"
}
```

## Étape 7: Test Interface Graphique (Swing)

### 7.1 Lancer l'interface utilisateur
```bash
mvn exec:java -Dexec.mainClass="ma.ensias.salles.ui.UserDashboard"
```

Actions possibles:
- Consulter les salles disponibles
- Créer une réservation
- Voir ses réservations
- Modifier/Annuler une réservation

### 7.2 Lancer l'interface admin
```bash
mvn exec:java -Dexec.mainClass="ma.ensias.salles.ui.AdminDashboard"
```

Actions admin:
- Gérer les salles (ajouter, modifier, supprimer)
- Voir toutes les réservations
- Gérer les utilisateurs

## Étape 8: Tests de Conflit

### Test 1: Réservation en conflit
```bash
# Créer première réservation
curl -X POST http://localhost:8081/api/reservations \
  -H "Content-Type: application/json" \
  -d "{\"utilisateur\":\"alice\",\"salleId\":1,\"date\":\"2026-01-27\",\"heureDebut\":\"10:00\",\"heureFin\":\"12:00\"}"

# Tenter une réservation qui chevauche (devrait échouer)
curl -X POST http://localhost:8081/api/reservations \
  -H "Content-Type: application/json" \
  -d "{\"utilisateur\":\"bob\",\"salleId\":1,\"date\":\"2026-01-27\",\"heureDebut\":\"11:00\",\"heureFin\":\"13:00\"}"
```
✅ Résultat attendu: `409 CONFLICT - Salle not available`

### Test 2: Modification avec conflit
```bash
# Essayer de modifier vers un créneau occupé
curl -X PUT http://localhost:8081/api/reservations/2 \
  -H "Content-Type: application/json" \
  -d "{\"salleId\":1,\"date\":\"2026-01-27\",\"heureDebut\":\"10:30\",\"heureFin\":\"11:30\"}"
```
✅ Résultat attendu: `409 CONFLICT`

## Étape 9: Tests Automatisés

### 9.1 Lancer les tests unitaires
```bash
mvn test
```

### 9.2 Tester les DAOs individuellement
```bash
mvn exec:java -Dexec.mainClass="ma.ensias.salles.dao.TestSalleDAO"
mvn exec:java -Dexec.mainClass="ma.ensias.salles.dao.TestReservationDAO"
```

## Scénario de Test Complet (Démo)

### Étape par étape:

1. **Démarrer tous les serveurs** (4 terminaux)
2. **Démarrer un client de notification** (terminal 5)
3. **Créer une réservation via REST**
   - Observer la notification en temps réel
4. **Consulter via SOAP**
   - Vérifier que la réservation apparaît
5. **Modifier via RMI**
   - Observer la notification UPDATE
6. **Annuler via REST**
   - Observer la notification CANCEL
7. **Tester un conflit**
   - Vérifier le rejet

## Dépannage

### Erreur MySQL Connection
```
Solution: Vérifier que MySQL est démarré et que DBConnection.java a les bons identifiants
```

### Port déjà utilisé
```bash
# Trouver le processus sur le port
netstat -ano | findstr :8081
# Tuer le processus
taskkill /PID <pid> /F
```

### ClassNotFoundException
```bash
# Nettoyer et recompiler
mvn clean install
```

## Ports Utilisés

- **8081**: REST API (JAX-RS)
- **8082**: SOAP Web Service (JAX-WS)
- **1099**: RMI Registry
- **9100**: Notification Server (TCP Sockets)
- **3306**: MySQL Database

---

✅ **Le projet est maintenant prêt pour les tests et la démonstration!**

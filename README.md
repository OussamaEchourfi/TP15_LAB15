# TP15 - Gestion de Banque avec Spring GraphQL

**Technologies utilisées :**
- Spring Boot 3.5.8
- Spring GraphQL
- Java 21
- H2 Database (en mémoire)
- Lombok + Maven

**Fonctionnalités implémentées :**
- Création de comptes (`COURANT` / `EPARGNE`)
- Dépôts et retraits avec mise à jour automatique du solde
- Queries et mutations GraphQL (`allComptes`, `compteById`, `totalSolde`, `compteTransactions`, `allTransactions`, `transactionStats`, `saveCompte`, `addTransaction`)
- Interface interactive **GraphiQL** (`http://localhost:8082/graphiql`) et console **H2** (`http://localhost:8082/h2-console`)

### Exécution rapide
```powershell
mvn spring-boot:run
```

### Captures d'écran

| Étape | Description | Capture |
|---|---|---|
| 1 | État initial de la base (liste `allComptes` vide) | ![État initial](captures/1.png) |
| 2 | Création d'un compte courant (`solde: 10000.0`) via `saveCompte` | ![Création de compte](captures/2.png) |
| 3 | Ajout d'un dépôt de `3500.0` sur le compte n°1 via `addTransaction` (`solde: 13500`) | ![Ajout de transaction](captures/4.png) |
| 4 | Consultation (`allComptes`, `compteById`, `totalSolde`, `transactionStats`) | ![Requêtes et statistiques](captures/3.png) |

**Requête finale validée :**
```graphql
query {
  allComptes {
    id
    solde
    dateCreation
    type
  }
  compteById(id: 1) {
    id
    solde
    type
  }
  totalSolde {
    count
    sum
    average
  }
  transactionStats {
    count
    sumDepots
    sumRetraits
  }
}
```

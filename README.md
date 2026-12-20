# portfolio-datomic

Projet d'exploration de [Datomic](https://www.datomic.com/) : gestion de portefeuilles d'investissement (utilisateurs, portefeuilles, actifs, transactions) avec évaluation à partir de prix de marché.

## Fonctionnalités

- Schéma Datomic pour les **utilisateurs**, **portefeuilles**, **actifs** et **transactions**.
- **Données initiales** (seed) : actifs, portefeuilles et un achat de départ.
- **Collecte de prix** de marché via une API externe (À ADAPTER : Alpha Vantage).
- **Valorisation** des portefeuilles à partir des transactions et des prix.
- Requêtes organisées par entité (utilisateurs, portefeuilles, actifs, transactions).
- Exploitation du temps de Datomic (historique, `as-of`) (À ADAPTER : retire si non utilisé).

## Prérequis

- Java 11 ou plus (À ADAPTER)
- [Leiningen](https://leiningen.org/)
- Datomic Pro (API Peer, `com.datomic/peer 1.0.7705`) installé localement
- Accès au dépôt Maven de Datomic configuré dans `~/.m2/settings.xml`
- Une clé d'API pour la source de prix (À ADAPTER)

## Installation et démarrage

```bash
git clone https://github.com/TON-UTILISATEUR/portfolio-datomic.git
cd portfolio-datomic
```

### 1. Démarrer le transacteur

```bash
./scripts/start-transactor.sh
```

Le script lance le transacteur Datomic. Vérifie le chemin de ton installation Datomic à l'intérieur (À ADAPTER).

### 2. Configurer la clé d'API

```bash
export ALPHAVANTAGE_API_KEY=ta_cle   # À ADAPTER : nom de la variable utilisée dans le code
```

Ne jamais versionner cette clé.

### 3. Lancer le projet

```bash
lein repl
```

```clojure
;; À ADAPTER : remplace par tes vraies fonctions
(require '[portfolio-datomic.bd.schema :as schema]
         '[portfolio-datomic.bd.seed.seed :as seed])

(schema/installer! conn)   ; crée le schéma
(seed/charger! conn)       ; charge les données initiales
```

Ou en ligne de commande :

```bash
lein run
```

### 4. Tests

```bash
lein test
```

## Structure du projet

```
portfolio-datomic/
├── project.clj
├── scripts/
│   └── start-transactor.sh        # Démarre le transacteur Datomic
├── src/portfolio_datomic/
│   ├── core.clj                   # Point d'entrée
│   ├── bd/
│   │   ├── schema.clj             # Schéma Datomic
│   │   ├── validation.clj         # Validation des données
│   │   └── seed/                  # Données initiales
│   │       ├── assets.clj
│   │       ├── portfolios.clj
│   │       ├── purchase_2026_10_13.clj
│   │       └── seed.clj
│   ├── queries.clj                # Requêtes (interface commune)
│   ├── queries/                   # Requêtes par entité
│   │   ├── users.clj
│   │   ├── portfolios.clj
│   │   ├── assets.clj
│   │   ├── asset_transactions.clj
│   │   └── system_transaction.clj
│   ├── market_data.clj            # Accès aux données de marché
│   ├── market_data_collector.clj  # Collecte des prix
│   ├── prices.clj                 # Gestion des prix
│   ├── trading.clj                # Transactions d'achat / vente
│   ├── valuation.clj              # Valorisation des portefeuilles
│   ├── format.clj                 # Formatage
│   └── time_utility.clj           # Utilitaires de dates
└── test/portfolio_datomic/
    ├── core_test.clj
    └── valuation_test.clj
```

## Modèle de données

| Entité       | Description                                    |
| ------------ | ---------------------------------------------- |
| Utilisateur  | Propriétaire d'un ou plusieurs portefeuilles   |
| Portefeuille | Regroupe des transactions sur des actifs       |
| Actif        | Titre négocié (symbole, devise, etc.)          |
| Transaction  | Achat ou vente d'un actif dans un portefeuille |

(À ADAPTER : ajoute les attributs principaux, par exemple `:asset/symbol`.)

## Dépendances principales

- Clojure 1.12.2
- Datomic Peer 1.0.7705
- clj-http et cheshire pour les appels HTTP et le JSON

## Remarques

- Les identifiants du dépôt Maven de Datomic et la clé d'API ne doivent jamais être commités.
- Pour une comparaison avec XTDB, voir le projet `portfolio-xtdb` (À ADAPTER : lien, ou retire cette ligne).

## Licence

Distribué sous la licence EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0. Voir `LICENSE`.

(ns portfolio-datomic.bd.seed.graph.interests
  (:require
   [datomic.api :as d]))


; liste de noeud parent avec leurs noeud enfants.
(def graph
  [[nil "Arts" "Informatique" "Sports" "Sciences" "Cuisine"]

   ["Arts" "Musique" "Cinéma" "Littérature" "Arts visuels"]
   ["Musique" "Jazz" "Rock" "Classique" "Électronique" "Hip-hop"]
   ["Jazz" "Bebop" "Jazz fusion" "Swing" "Free jazz"]
   ["Rock" "Punk" "Classic-rock" "Metal" "Rock progressif"]
   ["Punk" "hardcore-punk" "ska-punk" "post-punk"]
   ["Metal" "Heavy-metal" "Sludge" "Doom" "Death-metal" "Black-metal"]
   ["Death-metal" "Death-metal technique" "Death-metal mélodique"]
   ["Classique" "Baroque" "Classicisme" "Romantique" "Moderne"]
   ["Électronique" "Techno" "House" "Ambient"]
   ["Hip-hop" "Boom bap" "Trap"]
   ["Cinéma" "Science-fiction" "Documentaire" "Horreur" "Animation"]
   ["Science-fiction" "Cyberpunk" "Space opera"]
   ["Littérature" "Roman" "Poésie" "Bande dessinée"]
   ["Roman" "Polar" "Fantasy"]
   ["Arts visuels" "Peinture" "Photographie" "Sculpture"]

   ["Informatique" "Programmation" "Données" "Systèmes" "Intelligence artificielle"]
   ["Programmation" "Programmation fonctionnelle" "Programmation objet" "Programmation système"]
   ["Programmation fonctionnelle" "Clojure" "Haskell" "Elixir"]
   ["Programmation objet" "Java" "Smalltalk"]
   ["Programmation système" "C" "Rust"]
   ["Données" "Bases de données" "Traitement de données"]
   ["Bases de données" "Datomic" "SQL" "NoSQL"]
   ["SQL" "PostgreSQL" "Oracle"]
   ["NoSQL" "MongoDB" "Cassandra"]
   ["Traitement de données" "Spark" "Kafka"]
   ["Systèmes" "Systèmes distribués" "Systèmes d'exploitation" "Réseaux"]
   ["Systèmes d'exploitation" "Linux" "BSD"]
   ["Intelligence artificielle" "Apprentissage automatique" "Systèmes experts"]
   ["Apprentissage automatique" "Apprentissage profond" "Apprentissage par renforcement"]

   ["Sports" "Course" "Natation" "Sport équipe" "Plein air"]
   ["Course" "Marathon" "Sprint" "Course en sentier"]
   ["Natation" "Crawl" "Papillon"]
   ["Sport équipe" "hockey" "football" "basketball" "soccer"]
   ["Plein air" "Randonnée" "Escalade" "Ski de fond"]
   ["Escalade" "Escalade de bloc" "Escalade de glace"]

   ["Sciences" "Mathématiques" "Physique" "Biologie"]
   ["Mathématiques" "Algèbre" "Statistiques" "Théorie des graphes"]
   ["Physique" "Astronomie" "Mécanique quantique"]
   ["Biologie" "Génétique" "Écologie"]

   ["Cuisine" "Pâtisserie" "Cuisine du monde" "Fermentation"]
   ["Cuisine du monde" "Italienne" "Japonaise" "Mexicaine"]
   ["Fermentation" "Pain au levain" "Kombucha"]])


(defn to-transaction-data [graph]
  (vec
   (for [[parent & enfants] graph
         nom enfants]
     (cond-> {:db/id nom :interet/nom nom}
       parent (assoc :interet/parent parent)))))

(defn load-interest-data!
  [conn graph]
  (->> graph
       to-transaction-data
       (d/transact conn)
       deref))
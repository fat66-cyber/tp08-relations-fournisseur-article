 Partie1
 1-2 La dernière ligne de l'erreur
 Schema validation: missing column [fournisseur_id] in table [article]
 Explication : sans @JoinColumn, Hibernate cherche automatiquement fournisseur_id, alors que la colonne existante dans MariaDB s'appelle id_fou.
 
1-3 Prediction

Date : 29/12/2026

Avec LAZY :
em.find(Article.class, 1L) : 1 requête.
JPQL getResultList() : 1 requête.

Sans fetch (EAGER par défaut) :
em.find(Article.class, 1L) : 2 requêtes prévues.
JPQL getResultList() : 13 requêtes prévues.

Ces valeurs sont des prédictions. Les mesures seront ajoutées après exécution.

Résultat: pour LAZY

em.find(Article.class, 1L) : 1 requête SQL.
JPQL select a from Article a : 1 requête SQL.

Le chargement LAZY évite de charger les fournisseurs tant qu'ils ne sont pas utilisés.

Résultat: pour Eager
em.find(Article.class, 1L) : 1 requête SQL.
JPQL select a from Article a : 4 requêtes SQL.

Avec EAGER, Hibernate charge automatiquement les fournisseurs.
Pour le FIND, il utilise une jointure.
Pour JPQL, il effectue des requêtes supplémentaires pour récupérer les fournisseurs.

1-4:

Classe obtenue : Fournisseur$HibernateProxy.
getFournisseur() : aucune requête supplémentaire. 
getId() : aucune requête supplémentaire.
getNom() : déclenche une requête SQL supplémentaire.

Le proxy représente le fournisseur sans le charger immédiatement.
L'identifiant est accessible directement, mais l'accès au nom déclenche
le chargement réel de l'entité.

Erreur attendue : LazyInitializationException
Après la fermeture de la transaction, accéder au nom du fournisseur
déclenche une LazyInitializationException.

Le fournisseur n'avait pas été chargé avant la fermeture de la session.
Le proxy ne peut donc plus récupérer ses données.

2-5:
J'ai remplacé mappedBy = "fournisseur" par mappedBy = "id-fou"

2-6:

Hibernate signale que la propriété `id-fou` n'existe pas dans Article.
MappedBy doit désigner le nom de l'attribut Java de l'entité propriétaire,
et non le nom de la colonne SQL.

Correction : mappedBy = "fournisseur". 
 2-7
Ajout de la méthode `ajouterArticle()` dans Fournisseur.java.

Cette méthode :
Ajoute l'article à la liste du fournisseur.
Définit le fournisseur dans l'article avec `article.setFournisseur(this)`.

Les deux côtés de la relation sont synchronisés.

3-8 à 10
Les 3 tests passent avec succès.

Vérification de l'association entre Article et Fournisseur.
Vérification de la synchronisation des deux côtés avec ajouterArticle().
Vérification que le fournisseur n°1 possède 4 articles.

Résultat : 3 tests réussis, 0 échec, 0 erreur.

4-11 :
Test : suppression du fournisseur n°1 alors qu'il possède des articles.
Résultat : la suppression est refusée par la base de données à cause de la contrainte de clé étrangère.
Le fournisseur ne peut pas être supprimé tant que des articles lui sont associés.

4-12
Ajout temporaire de cascade = CascadeType.REMOVE dans la relation @OneToMany de Fournisseur.
Résultat : le test passe. Lorsqu'un fournisseur est supprimé, ses articles associés sont également supprimés.

4-13
Retrait de CascadeType.REMOVE.
Résultat : le test passe en vérifiant que la suppression du fournisseur est refusée lorsque des articles lui sont encore associés.

Conclusion — Agrégation et composition

Agrégation : les articles et le fournisseur ont des cycles de vie indépendants. La suppression du fournisseur ne supprime pas automatiquement les articles.

Composition : les articles dépendent du fournisseur. Avec CascadeType.REMOVE, la suppression du fournisseur entraîne celle de ses articles.

Conclusion générale : le choix de la cascade dépend de la relation métier et de la dépendance entre les cycles de vie des entités.
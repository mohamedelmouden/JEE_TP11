# 🔐 Spring Security JPA Authentication

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6.x-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.x-005F0F?style=flat-square&logo=thymeleaf&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)

> Système d'authentification persistant et sécurisé avec Spring Security, Spring Data JPA et BCrypt — développé dans le cadre du TP10 JEE à la FSTG.

---

## 📋 Table des matières

- [Aperçu](#-aperçu)
- [Fonctionnalités](#-fonctionnalités)
- [Architecture](#-architecture)
- [Prérequis](#-prérequis)
- [Installation](#-installation)
- [Configuration](#-configuration)
- [Structure du projet](#-structure-du-projet)
- [Comptes de test](#-comptes-de-test)
- [Captures d'écran](#-captures-décran)
- [Auteur](#-auteur)

---

## 🎯 Aperçu

Ce projet remplace l'authentification en mémoire (`InMemoryUserDetailsManager`) par une authentification **persistante basée sur une base de données MySQL**. Les utilisateurs et leurs rôles sont stockés en base, les mots de passe sont hashés avec **BCrypt** (force 12), et l'accès aux ressources est contrôlé par rôle via Spring Security.

---

## ✨ Fonctionnalités

- ✅ Authentification via base de données MySQL
- ✅ Hachage des mots de passe avec BCrypt (strength 12)
- ✅ Gestion des rôles : `ROLE_ADMIN`, `ROLE_USER`, `ROLE_MODERATOR`
- ✅ Relation `ManyToMany` entre utilisateurs et rôles
- ✅ `UserDetailsService` personnalisé
- ✅ Redirection dynamique selon le rôle après connexion
- ✅ Gestion des comptes désactivés (`active = false`)
- ✅ Initialisation automatique des données au démarrage
- ✅ Logs de connexion et d'audit
- ✅ Pages Thymeleaf avec affichage conditionnel selon les rôles
- ✅ Protection CSRF et gestion propre du logout

---

## 🏗️ Architecture

```
Client (Browser)
      │
      ▼
 Spring MVC (Controllers)
      │
      ▼
Spring Security Filter Chain
      │
      ├── DaoAuthenticationProvider
      │         │
      │         ▼
      │   CustomUserDetailsService
      │         │
      │         ▼
      │   UserRepository (JPA)
      │         │
      │         ▼
      │      MySQL DB
      │
      ├── BCryptPasswordEncoder
      └── SecurityFilterChain (routes & rôles)
```

### Modèle de données

```
┌─────────────┐         ┌──────────────┐         ┌─────────────┐
│    users    │         │  user_roles  │         │    roles    │
├─────────────┤         ├──────────────┤         ├─────────────┤
│ id          │──┐      │ user_id  (FK)│      ┌──│ id          │
│ username    │  └─────▶│ role_id  (FK)│◀─────┘  │ name        │
│ password    │         └──────────────┘         └─────────────┘
│ active      │
│ created_at  │
└─────────────┘
```

---

## 📦 Prérequis

| Outil | Version minimale |
|-------|-----------------|
| Java (JDK) | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |
| Spring Boot | 3.x |

---

## 🚀 Installation

### 1. Cloner le projet

```bash
git clone https://github.com/votre-username/spring-security-jpa.git
cd spring-security-jpa
```

### 2. Créer la base de données MySQL

```sql
CREATE DATABASE elmouden_security
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### 3. Configurer `application.properties`

```properties
# Base de données
spring.datasource.url=jdbc:mysql://localhost:3306/elmouden_security?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=votre_mot_de_passe

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# Serveur
server.port=8085
```

### 4. Lancer le projet

```bash
mvn spring-boot:run
```

L'application est disponible sur : **http://localhost:8085**

Les tables et les données de test sont créées **automatiquement** au premier démarrage.

---

## ⚙️ Configuration

### Dépendances Maven (`pom.xml`)

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-thymeleaf</artifactId>
    </dependency>
    <dependency>
        <groupId>org.thymeleaf.extras</groupId>
        <artifactId>thymeleaf-extras-springsecurity6</artifactId>
    </dependency>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

---

## 📁 Structure du projet

```
spring-security-jpa/
│
├── src/main/java/ma/fstg/security/
│   │
│   ├── config/
│   │   ├── SecurityConfig.java          # Chaîne de filtres, BCrypt, handlers
│   │   └── DatabaseInitializer.java     # Données de test au démarrage
│   │
│   ├── controllers/
│   │   └── AuthController.java          # Routes login, home, admin, 403
│   │
│   ├── entities/
│   │   ├── User.java                    # Entité utilisateur (@ManyToMany roles)
│   │   └── Role.java                    # Entité rôle
│   │
│   ├── repositories/
│   │   ├── UserRepository.java          # JPA + requêtes personnalisées
│   │   └── RoleRepository.java          # Recherche par nom, existsByName
│   │
│   └── services/
│       └── CustomUserDetailsService.java # Implémentation UserDetailsService
│
├── src/main/resources/
│   ├── templates/
│   │   ├── login.html                   # Page de connexion
│   │   ├── home.html                    # Tableau de bord utilisateur
│   │   ├── 403.html                     # Page accès refusé
│   │   └── admin/
│   │       └── dashboard.html           # Dashboard administrateur
│   │
│   └── application.properties           # Configuration datasource & JPA
│
└── pom.xml
```

---

## 👤 Comptes de test

Ces comptes sont automatiquement créés au démarrage par `DatabaseInitializer` :

| Utilisateur | Mot de passe | Rôle(s) | Statut | Redirection |
|-------------|-------------|---------|--------|-------------|
| `admin` | `Admin@2024!` | ADMIN, USER | ✅ Actif | `/admin/dashboard` |
| `moderator` | `Modo@2024!` | MODERATOR, USER | ✅ Actif | `/home` |
| `user` | `User@2024!` | USER | ✅ Actif | `/home` |
| `inactive` | `Inactive@123` | USER | ❌ Désactivé | Connexion refusée |

> **Note :** Les mots de passe sont hashés avec BCrypt (préfixe `$2a$12$...`) — jamais stockés en clair.

---

## 🔒 Routes protégées

| Route | Accès requis |
|-------|-------------|
| `/login` | Public |
| `/register` | Public |
| `/css/**`, `/js/**` | Public |
| `/home` | Authentifié |
| `/user/**` | `ROLE_USER` ou `ROLE_ADMIN` |
| `/admin/**` | `ROLE_ADMIN` uniquement |

---

## 🛡️ Sécurité

- **BCrypt strength 12** : résistant aux attaques brute-force modernes
- **CSRF activé** par défaut sur toutes les routes non-REST
- **Session détruite** au logout (`invalidateHttpSession + deleteCookies`)
- **Logs d'audit** : chaque connexion (réussie ou échouée) est tracée
- **Comptes désactivables** sans suppression (`active = false`)

---

## 👨‍💻 Auteur

**Mohamed El Mouden**  
Étudiant en Master — Faculté des Sciences et Techniques de Guelmim (FSTG)

[![GitHub](https://img.shields.io/badge/GitHub-mohamedelmouden-181717?style=flat-square&logo=github)](https://github.com/mohamedelmouden)

---
# video demo :


https://github.com/user-attachments/assets/9d7266ab-1720-4677-8c55-73116d9884dd



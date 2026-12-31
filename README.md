<div align="center">

# Könyvtár Backend

**REST API egy könyvtár-kezelő alkalmazáshoz – könyvek és kategóriák lekérdezése, keresés, felvétel, módosítás és törlés.**

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate_JPA-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit_5-25A162?style=for-the-badge&logo=junit5&logoColor=white)

</div>

---

## Bemutató

A projekt egy **Spring Boot** alapú REST API, amely egy könyvtár könyveit és kategóriáit szolgálja ki egy React frontend számára. Egy korábbi **Node.js / Express** backend átírása Java Spring Bootra, ugyanazokkal a végpontokkal, JSON formátumokkal és hibaüzenetekkel, így a frontend változtatás nélkül használható vele.

A kód háromrétegű felépítést követ (**controller → service → repository**), DTO-kat használ a bemenet és a kimenet leírására, és egy közös hibakezelő osztállyal egységes hibaválaszokat ad.

---

## Funkciók

- **Könyvek listázása** – az összes könyv, a kategória nevével együtt
- **Szűrés kategória szerint** – cím szerint rendezve
- **Keresés cím és szerző alapján** – szövegrészletre illeszkedő találatok, kis- és nagybetűre nem érzékenyen
- **Könyv felvétele, módosítása és törlése** – mezőellenőrzéssel és hibaüzenetekkel
- **Kategóriák lekérdezése** – név szerint rendezve
- **Egységes hibaformátum** – minden hiba `{"error": "..."}` alakban érkezik
- **Automata tesztek** – egységtesztek, controller- és repository-tesztek

---

## Tech stack

| Réteg | Technológia |
|---|---|
| Nyelv | [Java 21](https://openjdk.org/) |
| Keretrendszer | [Spring Boot 4](https://spring.io/projects/spring-boot) (Spring Web MVC) |
| Adatelérés | Spring Data JPA, Hibernate |
| Adatbázis | MariaDB 10.4 / MySQL (`utf8_hungarian_ci` illesztés) |
| Build eszköz | [Maven](https://maven.apache.org/) (Maven Wrapper) |
| Tesztelés | JUnit 5, Mockito, MockMvc, AssertJ, H2 (csak teszteléshez) |
| Fejlesztés | Spring Boot DevTools |

---

## Projektstruktúra

```
database
└── books.sql                   # táblák szerkezete és mintaadatok
src
├── main
│   ├── java/org/example/konyvtarbackendspr
│   │   ├── KonyvtarBackendSprApplication.java
│   │   ├── controller          # HTTP réteg: útvonalak, kérések, válaszok
│   │   │   ├── BookController
│   │   │   └── CategController
│   │   ├── service             # üzleti logika, ellenőrzések, tranzakciók
│   │   │   └── BookService
│   │   ├── repository          # adatbázis-elérés (Spring Data JPA)
│   │   │   ├── BookRepository
│   │   │   └── CategRepo
│   │   ├── model               # JPA entitások
│   │   │   ├── Book
│   │   │   └── Category
│   │   ├── dto                 # kérés- és válaszobjektumok (record-ok)
│   │   │   ├── BookDto
│   │   │   ├── BookRequest
│   │   │   ├── BookCreatedDto
│   │   │   ├── BookUpdateRequest
│   │   │   └── BookUpdatedDto
│   │   └── exception           # egyéni kivételek és közös hibakezelő
│   │       ├── BadRequestException
│   │       ├── NotFoundException
│   │       └── GlobalExceptionHandler
│   └── resources
│       └── application.properties
└── test
    └── java/org/example/konyvtarbackendspr
        ├── controller/BookControllerTest
        ├── service/BookServiceTest
        └── repository/BookRepositoryTest
```

---

## API végpontok

Az alap URL helyi futtatásnál: `http://localhost:8000`

| Metódus | Útvonal | Leírás |
|---|---|---|
| `GET` | `/books/categories` | Az összes kategória, név szerint rendezve |
| `GET` | `/books/books` | Az összes könyv a kategória nevével |
| `GET` | `/books/categ/{categId}` | Egy kategória könyvei, cím szerint rendezve |
| `GET` | `/books/title/{searchedText}` | Keresés a cím szövegrészlete alapján |
| `GET` | `/books/author/{author}` | Keresés a szerző nevének szövegrészlete alapján |
| `POST` | `/books` | Új könyv felvétele |
| `PUT` | `/books/{id}` | Könyv módosítása (a kategória nem módosul) |
| `DELETE` | `/books/{id}` | Könyv törlése |

### Példák

**`GET /books/books`**

```json
[
  {
    "id": 2,
    "title": "Neuromancer",
    "author": "William Gibson",
    "description": "A cyberpunk műfaj úttörője, mesterséges intelligenciával és virtuális valósággal.",
    "category": "Sci-Fi",
    "cover": "https://res.cloudinary.com/myblog2024/image/upload/v1742498128/books/william_gibson_-_neuromancer_b1_300dpi_cover_ta2jx7.jpg",
    "rating": 3.2
  }
]
```

**`POST /books`** – minden mező kötelező

```json
{
  "title": "Dűne",
  "author": "Frank Herbert",
  "description": "Egy sivatagbolygó és a fűszer története.",
  "category_id": 1,
  "cover": "https://pelda.hu/dune.jpg",
  "rating": 4.5
}
```

Válasz (`200`):

```json
{
  "id": 10,
  "title": "Dűne",
  "author": "Frank Herbert",
  "description": "Egy sivatagbolygó és a fűszer története.",
  "category_id": 1,
  "cover": "https://pelda.hu/dune.jpg",
  "rating": 4.5
}
```

**`PUT /books/{id}`** – minden mező kötelező, a `category_id` nem része a módosításnak

```json
{
  "title": "Dűne (új kiadás)",
  "author": "Frank Herbert",
  "description": "Frissített leírás.",
  "cover": "https://pelda.hu/dune2.jpg",
  "rating": 5
}
```

**`DELETE /books/{id}`**

```json
{ "msg": "Sikeres törlés!" }
```

### Státuszkódok és hibák

Minden hiba egységes formátumban érkezik: `{"error": "hibaüzenet"}`

| Kód | Mikor | Üzenet |
|---|---|---|
| `200` | A kérés sikeres | – |
| `400` | Hiányzó mező (`POST`, `PUT`) | `Minden mező kötelező!` |
| `400` | Nem létező `category_id` (`POST`) | `A megadott kategória nem létezik!` |
| `404` | Nem létező könyv (`PUT`, `DELETE`) | `A megadott könyv nem létezik!` |
| `500` | Adatbázishiba | `Adatbázis hiba!` |

---

## Telepítés és futtatás

### Előfeltételek

- [Java 21](https://openjdk.org/) (JDK)
- MySQL vagy MariaDB szerver
- Git

A Maven telepítése nem szükséges, a projekttel érkező Maven Wrapper (`mvnw`) használható.

### 1. Repo klónozása

```bash
git clone https://github.com/FMarcell06/konyvtarBackendSpr.git
cd konyvtarBackendSpr
```

### 2. Adatbázis létrehozása

Az alkalmazás nem hozza létre a táblákat, ezért a `database/books.sql` fájlt importálni kell. Ez létrehozza a két táblát, és feltölti őket mintaadatokkal (4 kategória, 18 könyv).

Parancssorból:

```bash
mysql -u root -e "CREATE DATABASE books CHARACTER SET utf8 COLLATE utf8_hungarian_ci;"
mysql -u root books < database/books.sql
```

Vagy phpMyAdminban: hozz létre egy `books` nevű adatbázist, és az **Importálás** fülön töltsd fel a `books.sql` fájlt.

#### Az adatbázis szerkezete

**`categories`**

| Oszlop | Típus | Megjegyzés |
|---|---|---|
| `id` | `int` | elsődleges kulcs, auto increment |
| `name` | `varchar(255)` | egyedi, kötelező |

**`books`**

| Oszlop | Típus | Megjegyzés |
|---|---|---|
| `id` | `int` | elsődleges kulcs, auto increment |
| `title` | `varchar(255)` | kötelező |
| `author` | `varchar(255)` | kötelező |
| `description` | `text` | |
| `category_id` | `int` | idegen kulcs a `categories` táblára (`ON DELETE SET NULL`) |
| `cover` | `varchar(200)` | a borítókép URL-je |
| `rating` | `float` | értékelés |

A táblák kódolása `utf8`, az illesztés (collation) `utf8_hungarian_ci`, ezért a szövegkeresés kis- és nagybetűre nem érzékeny.

### 3. Kapcsolat beállítása

A `src/main/resources/application.properties` fájlban add meg a saját adataidat:

```properties
server.port=8000

spring.datasource.url=jdbc:mysql://localhost:3306/books
spring.datasource.username=root
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
```

> Valódi jelszót ne tölts fel a GitHubra. Éles használatnál érdemes környezeti változót használni (pl. `spring.datasource.password=${DB_PASSWORD}`).

### 4. Indítás

```bash
./mvnw spring-boot:run
```

Windowson: `mvnw.cmd spring-boot:run`. Az alkalmazás ezután elérhető a `http://localhost:8000` címen, például: <http://localhost:8000/books/categories>

---

## Tesztelés

```bash
./mvnw test
```

| Teszt | Mit ellenőriz | Eszköz |
|---|---|---|
| `BookServiceTest` | az üzleti logika: mezőellenőrzés, mentés, módosítás, törlés, kivételek | JUnit 5 + Mockito |
| `BookControllerTest` | HTTP réteg: útvonalak, JSON-ok, a kivételek átfordítása státuszkódra | `@WebMvcTest` + MockMvc |
| `BookRepositoryTest` | az egyéni lekérdezések (kategória, cím, szerző szerinti szűrés) | `@DataJpaTest` + H2 |

A repository-tesztek beágyazott H2 adatbázison futnak, így nem érintik a valódi adatokat. A H2 a szövegkeresésnél megkülönbözteti a kis- és nagybetűt, míg a valódi adatbázis `utf8_hungarian_ci` illesztése nem, ezért a repository-tesztek a pontos kis- és nagybetűs találatokat ellenőrzik.

---

## Az Expressről a Springre

| Express.js | Spring Boot |
|---|---|
| `app.get()`, `app.post()`, … | `@RestController` + `@GetMapping`, `@PostMapping`, … |
| `mysql.createConnection()` + `db.query()` | Spring Data JPA, `Repository` interfészek, `@Query` |
| `req.params` | `@PathVariable` |
| `req.body` (`express.json()`) | `@RequestBody` + DTO record-ok |
| `resp.status(404).json({...})` | egyéni kivételek + `@RestControllerAdvice` |
| `cors()` | `@CrossOrigin` |
| `configDB.js` | `application.properties` |

---

## Megjegyzések

- A CORS jelenleg minden eredetre engedélyezett (`@CrossOrigin`), ami fejlesztéshez megfelelő. Éles környezetben érdemes a frontend címére korlátozni.
- Az API-nak nincs hitelesítése, bárki hívhatja a módosító végpontokat.
- A lekérdezések belső illesztést használnak (mint az eredeti Express kód), ezért a kategória nélküli könyvek (`category_id` = `NULL`) nem jelennek meg a listákban.

---

## Licenc

Ez a projekt szabadon felhasználható tanulási és személyes célokra.

---

<div align="center">

Készítette: **[Forgó Marcell](https://github.com/FMarcell06)**

</div>
# Refactoring Project

A refactor of [Coffee-Shop-Management-System](https://github.com/xeolxz/Coffee-Shop-Management-System),
a JavaFX + MySQL desktop app for running a coffee shop (sign in, food menu, orders, sales, employees).

The original app keeps everything in one package: each screen is an FXML file plus a controller
that runs its own SQL, opens its own connections and handles navigation. This project rebuilds it
as MVC with **one controller**, thin views, and a small set of design patterns, one layer at a time.

> **Status:** skeleton only. Every class is a stub with a short description of its job.
> The code is moved over and refactored layer by layer in later pull requests.

## Build and run

Requires JDK 17+ and Maven 3.8+. JavaFX and the MySQL driver are pulled in by Maven.

```bash
mvn verify          # compile and run the tests
mvn javafx:run      # start the app
```

Database setup:

1. Create the database with [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql).
2. Copy `src/main/resources/db.properties.example` to `db.properties` in the same folder and fill in
   your MySQL URL, user and password. `db.properties` is git-ignored.

## Structure

```
src/main/java/coffeeshop/
├── App.java            JavaFX entry point; hands the window to AppController
├── domain/             Plain data: Role, UserSession, AccountProfile, Product, ProductType,
│                       CartLine, Cart, Employee, EmployeeCategory, BloodGroup, Sale
├── order/              State pattern: Order, OrderState, BuildingState, AwaitingPaymentState
├── data/               Database access
│                       ConnectionProvider (Singleton), JdbcRepository (Template Method),
│                       Product/Employee/Account/SaleRepository
├── service/            Facades the controller talks to:
│                       AuthService, ProductService, EmployeeService, OrderService, SalesService
├── validation/         Chain of Responsibility: Validator, FormData
├── image/              Adapter: ProductImage, StoredImageAdapter, FileImageAdapter
├── controller/         AppController (the single controller) and Screen (every screen + its FXML)
└── view/               One thin view class per FXML: @FXML fields, forwards events to AppController

src/main/resources/
├── coffeeshop/fxml/    FXML layouts (moved over screen by screen)
├── coffeeshop/css/     Stylesheets (copied from the original app)
├── coffeeshop/images/  Images (copied from the original app)
├── db/schema.sql       Database schema
└── db.properties.example

src/test/java/coffeeshop/   Unit tests, mirroring the main packages
```

### How a request flows

```
FXML  ->  view (thin)  ->  AppController  ->  service (Facade)  ->  repository  ->  MySQL
                                |                   |
                         Screen navigation     validation chain, order state, image adapters
```

- **Views** never run SQL or switch screens. They only read inputs and call `AppController`.
- **AppController** owns the `UserSession`, moves between `Screen`s and blocks admin-only screens
  (dashboard, employees, sales) for employees.
- **Services** hide the repositories, validation and order logic behind a few simple methods.
- **Repositories** extend `JdbcRepository`, which handles connections, statements and closing,
  so each repository only binds parameters and maps rows.

## Design patterns used

| Pattern | Where | Problem it fixes in the original |
| --- | --- | --- |
| Singleton | `data.ConnectionProvider` | ~30 copies of `DriverManager.getConnection` with hard-coded credentials, never closed |
| Template Method | `data.JdbcRepository` | Same open/prepare/execute/close code repeated in every controller |
| Facade | `service.*` | Controllers talking to the database directly |
| State | `order.*` | Order flow tracked with flags and a database table as the cart |
| Chain of Responsibility | `validation.*` | Long `if/else` validation blocks copied between forms |
| Adapter | `image.*` | Blob/file/Image conversion code duplicated across screens |

## Refactoring plan

1. **MVC base layer:** domain classes, repositories, services, `AppController` + `Screen`, thin views.
2. **Must-have patterns:** Singleton, Template Method, Facade.
3. **Second layer:** State, Builder (`Employee.Builder`), Chain of Responsibility, Adapter.

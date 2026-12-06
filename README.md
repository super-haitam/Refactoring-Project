# Coffee Shop Management System: Refactoring Project

## Project overview

This project is a refactoring of [Coffee-Shop-Management-System](https://github.com/nayemuddinn/Coffee-Shop-Management-System),
a JavaFX + MySQL desktop application for running a coffee shop: staff accounts, food menu, orders,
sales records and employee records.

In the original application, each screen was an FXML file plus a controller that ran its own SQL,
opened its own database connections and handled navigation, all in one package and with no tests.
This project keeps the same features and the same database, but rebuilds the code as **MVC with a
single controller**, thin views and a small set of design patterns, and adds 135 automated tests
and a CI pipeline.

The application has two kinds of users:

| Actor | Can do |
| --- | --- |
| **Employee** | Sign up, sign in, reset password (username + PIN), take orders, manage the food menu, edit profile and password, sign out |
| **Admin** | Everything an employee can, plus the dashboard, employee management and sales records |

## Setup

### Requirements

- JDK 17 or newer
- Maven 3.8 or newer (JavaFX and the MySQL driver are downloaded by Maven)
- MySQL 8 (or MariaDB) running locally

### 1. Get the code

```bash
git clone https://github.com/super-haitam/Refactoring-Project.git
cd Refactoring-Project
```

### 2. Create the database

```bash
mysql -u root -p < src/main/resources/db/schema.sql
```

This creates the `coffeeshop` database and its tables. They are the same tables as in the original
application, so an existing database from it also works.

Sign-up only creates employee accounts, so create the first admin account by hand:

```sql
USE coffeeshop;
INSERT INTO adminlogininfo (username, name, email, phone, password, pin)
VALUES ('admin', 'Admin', 'admin@coffeeshop.local', '0600000000', 'admin', '1234');
```

| Table | Holds | Used by |
| --- | --- | --- |
| `adminlogininfo` | Admin login accounts (username, password, PIN) | `AccountRepository` |
| `employeelogininfo` | Employee login accounts, created by Sign Up | `AccountRepository` |
| `allemployeeinfo` | Staff records shown in the Employees screen | `EmployeeRepository` |
| `allfoodmenu` | Products: ID, name, price, type, image | `ProductRepository` |
| `salesinfo` | One row per paid order: order number, date, amount | `SaleRepository` |

### 3. Configure the connection

Copy the example file and fill in your MySQL user and password:

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

```properties
db.url=jdbc:mysql://localhost:3306/coffeeshop
db.user=root
db.password=your-password
```

`db.properties` is git-ignored, so your password is never committed. If this file is missing, or
MySQL is not running, the application shows *"Cannot reach the database"*.

### 4. Build and run

```bash
mvn verify          # compile and run the 97 tests (no database needed)
mvn javafx:run      # start the application
```

## Usage

1. **Sign in.** Choose *Admin* or *Employee* on the login screen and enter a username and password
   (for example `admin` / `admin` with the account created above).
2. **Create an employee account.** Use *Sign Up* on the login screen. The new employee can sign in
   at once and is also listed in the admin's *Employees* screen.
3. **Forgot your password?** Use *Forgot password* with your username and recovery PIN.
4. **Take an order** (*Order* screen). Add products from the menu or by product ID, change
   quantities, then click *Proceed* and *Pay*. The sale is recorded with an order number.
5. **Manage the food menu** (*Food Menu* screen). Add a product with its name, price, type and
   image, or delete one.
6. **Admin screens.** *Dashboard* shows the statistics, *Employees* adds, lists and deletes staff
   records, and *Sales* lists every recorded sale. Employees who open these screens get
   *Access denied*.
7. **Settings.** Edit your profile or change your password, and sign out from the menu.

## Architecture

```
src/main/java/coffeeshop/
├── App.java            JavaFX entry point; hands the window to AppController
├── domain/             Plain data: Role, UserSession, AccountProfile, Product, ProductType,
│                       CartLine, Cart, Employee (+ Builder), EmployeeCategory, BloodGroup, Sale
├── order/              State pattern: Order, OrderState, BuildingState, AwaitingPaymentState
├── data/               Database access
│                       ConnectionProvider (Singleton), JdbcRepository (Template Method),
│                       Product/Employee/Account/SaleRepository
├── service/            Facades the controller talks to:
│                       AuthService, ProductService, EmployeeService, OrderService, SalesService
├── image/              Adapter: ProductImage, StoredImageAdapter, FileImageAdapter
├── controller/         AppController (the single controller) and Screen (every screen + its FXML)
└── view/               One thin view class per FXML: reads inputs, shows results,
                        forwards every event to AppController

src/main/resources/
├── coffeeshop/fxml/    FXML layouts
├── coffeeshop/css/     Stylesheets
├── coffeeshop/images/  Images
├── db/schema.sql       Database schema
└── db.properties.example

src/test/java/coffeeshop/   Unit tests (JUnit 5 + Mockito), mirroring the main packages
```

### How a request flows

```
FXML  ->  view (thin)  ->  AppController  ->  service (Facade)  ->  repository  ->  MySQL
                                |                   |
                         Screen navigation     order state, image adapters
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
| Builder | `domain.Employee.Builder` | Employee created with a long list of positional arguments |
| Adapter | `image.*` | Blob/file/Image conversion code duplicated across screens |

## Tests and CI

- `mvn verify` runs 135 unit tests (domain 56, data 36, service 43). They use Mockito stubs
  instead of MySQL, so they run in a few seconds without a database.
- GitHub Actions (`.github/workflows/ci.yml`) builds the project and runs the tests on every push
  and pull request to `main`. Pushing a tag such as `v1.0.0` also publishes a release.

## Known limitations (kept from the original application)

- Every employee, not only the admin, can change the food menu.
- The dashboard statistics are fixed values, not computed from the sales.

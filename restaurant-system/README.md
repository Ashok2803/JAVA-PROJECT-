# Restaurant Ordering System (Java)

A console application that manages a restaurant's menu, customers and orders.
Built to demonstrate Object-Oriented Programming in Java: abstraction,
inheritance, polymorphism, interfaces (Strategy pattern), encapsulation, an
enum-based state machine and custom exception handling, plus collections,
streams and file persistence.

Requires **JDK 17 or newer** (developed and tested on JDK 21). No external
libraries: everything builds with the JDK alone.

## Features

- Menu of four item types: **Starter**, **Main course**, **Drink**, **Dessert**
- Three customer types with different pricing rules:
  **Regular** (no discount), **Loyalty** (10% off, earns points),
  **Corporate** (5% off orders of 80.00 or more)
- Order life cycle: `OPEN -> PLACED -> PREPARING -> SERVED -> PAID`, cancellable until cooking starts
- Stock is reserved when an item is added and returned when an order is cancelled
- Receipts with discount, total, included VAT and estimated preparation time
- Keyword search (name, category, details), sales report by category, revenue
- Menu, stock and customers saved to and loaded from CSV files
- Business-rule violations reported through custom checked exceptions
- Scripted demo mode, deterministic output (no clock involved)
- 18 automated tests with a dependency-free test runner
- All money is stored as whole cents (`long`), never `double`

## Build and run

From the project root:

```bash
# compile
mkdir -p out
javac -d out $(find src -name '*.java')        # Linux / macOS
# Windows (PowerShell): javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName

# interactive application
java -cp out restaurant.Main

# scripted demo
java -cp out restaurant.Main --demo

# tests (exit code 1 if any test fails)
java -cp out restaurant.TestRunner
```

Sample customer ids: `C1` (regular), `C2` (loyalty), `C3` (corporate).
Sample item ids: `S1`-`S2` starters, `M1`-`M3` mains, `D1`-`D2` drinks, `T1`-`T2` desserts.

### Menu

| Option | Action |
|---|---|
| 1 | Show the menu |
| 2 | Search by keyword |
| 3 | New order (asks for a customer id) |
| 4 | Add item to an order (order id, item id, quantity) |
| 5 | Advance an order to its next state |
| 6 | Cancel an order |
| 7 | Print a receipt |
| 8 | Sales report |
| 9 | Save to `data/` |
| 0 | Exit |

If a `data/` folder from a previous save exists, it is loaded on start-up.
Open (unpaid) orders are not saved.

## Project structure

```
src/main/java/restaurant/
  Main.java                    entry point
  model/                       domain classes
    MenuItem                   abstract base class
    Starter, MainCourse, Drink, Dessert
    Customer                   abstract base class
    RegularCustomer, LoyaltyCustomer, CorporateCustomer
    DiscountPolicy             strategy interface
    NoDiscount, PercentDiscount, BulkDiscount
    Order, OrderLine, OrderStatus, Money
  exception/                   RestaurantException and three specific subclasses
  service/Restaurant.java      business rules and collections
  storage/CsvStorage.java      save and load
  ui/                          ConsoleApp, DemoRunner, SampleData
src/test/java/restaurant/TestRunner.java
```

## OOP concepts and where to find them

| Concept | Where |
|---|---|
| Abstraction | `MenuItem`, `Customer` (abstract classes with abstract methods) |
| Inheritance | Four item types extend `MenuItem`; three customer types extend `Customer` |
| Polymorphism | `getPrepMinutes`, `getVatRate`, `getDetails`, `getDiscountPolicy`, `recordPurchase` behave differently per subclass; `Order` and `Restaurant` use only the base types |
| Interface / Strategy | `DiscountPolicy` with three implementations; `Comparable<MenuItem>` for sorting |
| Encapsulation | private fields, stock changed only via `take`/`restock`, read-only collection views, package-private `OrderLine` mutator |
| State machine | `OrderStatus` enum knows its successor; `Order.advance()` and `cancel()` enforce the rules |
| Exceptions | `RestaurantException` -> `ItemNotFoundException`, `OutOfStockException`, `InvalidOrderStateException` |
| Collections / streams | `LinkedHashMap`, `Collectors.groupingBy`, `summingLong`, filtered and sorted searches |

## Rules

| Item type | Prep time | VAT |
|---|---|---|
| Starter | 5 min | 7% |
| Main course | 15 min | 7% |
| Drink | 2 min | 19% |
| Dessert | 4 min | 7% |

Prices are gross (VAT included). An order is ready when its slowest item is.
Loyalty customers earn one point per whole euro paid.

## Author

Ashok Prajapati (GH1048655)

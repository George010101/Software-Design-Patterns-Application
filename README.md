# Title: Custom Car Configurator & Dealership Engine
# Authors: Georg Thamer Francis and Said JRAD
# Presented to: Prof.Dr. Ibrahim Karliaga
# Course: Software Design Patterns

This is a **Java 17 Maven** which resembles a custom car configurator and dealership engine. project employs 3 GoF software design patterns:
1- Builder (car configurator)
2- Decorator (dealership pricing enginer)
3- Proxy (vehicle-financing workflow respectively)
With core SOLID principles. 
---
### Table of Contents

1. [Project Overview](#project-overview)
2. [Pre-requisites](#prerequisites)
3. [Build & Run](#build--run)
4. [Project Structure](#project-structure)
5. [Usage Examples](#usage-examples)
6. [Employed Design Patterns](#design-patterns--detailed-explanation)
7. [Applied SOLID Principles](#solid-principles--detailed-explanation)
---

### Project Overview

The software resembles three real-world dealership operations:

1- Car Construction: Builder builds a vehicle piece by piece(1 Engine, 1 Chassis, 4 Tires, 1 Interior Package). A car is flagged *ready* only after all compulsory parts are attached. |
2- Pricing Engine: Applies one or many dynamic pricings changes (decorators) on a base MSRP: 
2.1: Trade-In Discount: −$5 000 flat
2.2: Luxury Tax: +8%
2.3: Dealership Markup (+15 %) : in any order. |
3- Financing / Credit Check: Implements a guarding proxy to protect the external Equifax credit-bureau API which validates the matching SSN format with a Regex and logs time stamps prior to permiting API calls. |

---

### Prerequisites

- Java 17+ (tested with OpenJDK 17)
- Apache Maven 3.8+

---

### Build & Run

```bash
# Clone / navigate to the project
cd car-configurator-dealership

# Compile and run all tests
mvn clean compile test

# Run the demo
mvn exec:java -Dexec.mainClass="com.dealership.DealershipDemo"

# Package as a JAR and run
mvn clean package -q
java -jar target/car-configurator-dealership-1.0.0.jar
```
---
### Project Structure 
```
car-configurator-dealership/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/dealership/
    │   │   ├── DealershipDemo.java            ← Demo / main class
    │   │   ├── builder/
    │   │   │   ├── Car.java                   ← Immutable product
    │   │   │   ├── CarBuilder.java            ← Builder (fluent API)
    │   │   │   ├── Engine.java                ← Part record
    │   │   │   ├── Chassis.java               ← Part record
    │   │   │   ├── Tire.java                  ← Part record
    │   │   │   └── InteriorPackage.java       ← Part record
    │   │   ├── decorator/
    │   │   │   ├── PricingComponent.java       ← Component interface
    │   │   │   ├── BaseMsrpPricing.java        ← Concrete component
    │   │   │   ├── PricingDecorator.java        ← Abstract decorator
    │   │   │   ├── TradeInDiscount.java         ← Concrete decorator (−$5 000)
    │   │   │   ├── LuxuryTax.java               ← Concrete decorator (+8 %)
    │   │   │   └── DealershipMarkup.java        ← Concrete decorator (+15 %)
    │   │   └── proxy/
    │   │       ├── ICreditBureau.java           ← Interface (abstraction)
    │   │       ├── CreditCheckResult.java       ← Value object
    │   │       ├── EquifaxCreditBureau.java     ← Real subject (mock API)
    │   │       └── CreditBureauProxy.java       ← Protective proxy
    │   └── resources/
    │       └── logback.xml                      ← SLF4J / Logback config
    └── test/java/com/dealership/
        ├── builder/CarBuilderTest.java          ← 16 tests
        ├── decorator/PricingDecoratorTest.java  ← 10 tests
        └── proxy/CreditBureauProxyTest.java     ← 12 tests (incl. Mockito)
```
---
### Usage Examples

#### 1. Build a Car (Builder Pattern)
```java
Car car = new CarBuilder()
        .model("2026 Apex GT Sport")
        .engine(new Engine("V6 Twin-Turbo", 365))
        .chassis(new Chassis("Coupe", "Aluminum"))
        .tires(new Tire("Michelin", "245/40R18"))          // adds 4 identical
        .interiorPackage(new InteriorPackage(
                "Premium Leather",
                "Heated seats, Panoramic sunroof, Navigation"))
        .baseMsrp(48_500.00)
        .build();

System.out.println(car.isReady());   // true
```

An incompleted car (e.g., missing tires) will have `isReady() == false`.

#### 2. Apply Stack of Pricing Layers (Decorator Pattern)

```java
PricingComponent pricing = new BaseMsrpPricing(car);       // $48,500
pricing = new TradeInDiscount(pricing);                      // −$5,000  → $43,500
pricing = new LuxuryTax(pricing);                            // +8 %     → $46,980
pricing = new DealershipMarkup(pricing);                     // +15 %    → $54,027

System.out.printf("Final price: $%,.2f%n", pricing.getPrice());
System.out.println(pricing.getDescription());   // full breakdown
```

 Different stacking orders outputs different totals, exactly like real-world dealership paperwork.

#### 3. Run a Credit Check (Proxy Pattern)

```java
// DIP: we depend on ICreditBureau, not on EquifaxCreditBureau
ICreditBureau bureau = new CreditBureauProxy(new EquifaxCreditBureau());

CreditCheckResult result = bureau.checkCredit("123-45-8901");
System.out.println(result.approved());     // true
System.out.println(result.creditScore());  // ~790

// Invalid SSN → proxy blocks the call
bureau.checkCredit("bad-ssn");  // throws IllegalArgumentException
```
---
### Design Patterns : Detailed Explanation

---

#### 1. Builder Pattern : Car Construction

Intent: Separate the construction of a car from its representation, enabling creattion of different car representations.

Where it lives:
1. `CarBuilder.java` : the builder itself
2. `Car.java` : the immutable product
3. `Engine.java`, `Chassis.java`, `Tire.java`, `InteriorPackage.java` : individual parts

**How it works:**

`CarBuilder` exposes a fluent API where each setter returns `this`, allowing method chaining:

```java
public CarBuilder engine(Engine engine) {
    this.engine = engine;
    log.info("Installed engine: {}", engine);
    return this;
}
```
The `build()` method confirms that all compulsory pieces of a car (1 Engine, 1 Chassis, 4 Tires, 1 Interior Package) has been assembled before setting the `ready` flag as true:

```java
public Car build() {
    boolean ready = isComplete(); 
    ...
    return new Car(model, engine, chassis, new ArrayList<>(tires), interiorPackage, baseMsrp, ready);
}
```

The product (`Car`) is constant: A tire list wrapped with `Collections.unmodifiableList()` with all fields being `final`.

Enforcement of constraints:
- Adding a 5th tire throws: `IllegalStateException` (see `CarBuilder.addTire()`)
- Negative car base price throws: `IllegalArgumentException` (see `CarBuilder.baseMsrp()`)

Tests: `CarBuilderTest.java`: confirm and outputs the existing completed builds and incompleted builds (missing pieces), in addition to validation edge cases.
---

#### 2. Decorator Pattern : Dynamic Pricing

Intent: Adjust car(Object) pricings dynamically, where every change is in the form of a decorator. 

Where it lives:
1. `PricingComponent.java`: The Component interface (`getPrice()`, `getDescription()`)
2. `BaseMsrpPricing.java`: The Concrete Component (returns base MSRP unchanged)
3. `PricingDecorator.java: The Abstract Decorator (wraps another `PricingComponent`)
4. `TradeInDiscount.java` : Concrete Decorator (−$5,000 flat)
5. `LuxuryTax.java` : Concrete Decorator (+8 %)
6. `DealershipMarkup.java` : Concrete Decorator (+15 %)

**How it works:**
Each decorator wraps a single `PricingComponent` and performs a price modification of its own when applied to a base price:

```java
// TradeInDiscount.java
@Override
public double getPrice() {
    double adjusted = wrapped.getPrice() - DISCOUNT;  // delegates then adjusts
    return adjusted;
}
```

Since each decorator *is a* `PricingComponent`, they are **stackable in any order**:

```java
PricingComponent pricing = new BaseMsrpPricing(car);
pricing = new DealershipMarkup(pricing);    // outer layer
pricing = new LuxuryTax(pricing);           // middle layer
pricing = new TradeInDiscount(pricing);     // innermost adjustment
```

The `getDescription()` method outputs a human-readable breakdown.

Tests: `PricingDecoratorTest.java` : Verifies each decorator separately, verifies the diverse stacking orders, and that order matters such that different stackings result in different totals. 

---
#### 3. Proxy Pattern : Credit Check Protection

Intent: Credit check guarding, providing an alternative for an object to control access to it.

**Where it lives:**
- `ICreditBureau.java` : the Subject interface
- `EquifaxCreditBureau.java` : the Real Subject (mock Equifax API)
- `CreditBureauProxy.java` : the Proxy (protective / logging proxy)
- `CreditCheckResult.java` : value object for results

**How it works:**
Prior to assigning to the real bureau, `CreditBureauProxy` implements the same `ICreditBureau` interface as the real service:

1. Validates SSN format (must match `XXX-XX-XXXX`):
   ```java
   // CreditBureauProxy.java
   if (ssn == null || !SSN_PATTERN.matcher(ssn).matches()) {
       throw new IllegalArgumentException("Invalid SSN format...");
   }
   ```

2. Logs a timestamp for auditing:
   ```java
   Instant now = Instant.now();
   log.info("PROXY: Credit check requested at {} for SSN ***-**-{}", now, ssn.substring(7));
   ```

3. Delegates to the real service solely if validation passes:
   ```java
   return realBureau.checkCredit(ssn);
   ```

The real `EquifaxCreditBureau` would be deterministic. Here it infers a mock credit score out of the last 4 digits of the SSN.

Tests: `CreditBureauProxyTest.java` : uses Mockito to verify:
1. Valid: Assign exactly once to the real bureau
2. Invalid SSNs: ne of 8 variants, proxy blocks the call. tested via `@ParameterizedTest`) and`verifyNoInteractions(mockBureau)`
3. Record high/low scores of integrated tests with the real `EquifaxCreditBureau. 

---

### SOLID Principles : Detailed Explanation

#### 1. Single Responsibility Principle (SRP)

> *A class should have only one reason to change.*

1. Class: CarBuilder: solely attaches physical car parts together. Knows nothing about pricing or financing.
2. Class: BaseMsrpPricing: Provides the starting price only. Does not know how to build a car or check credit.
3. Class: TradeInDiscount / LuxuryTax / DealershipMarkup: Each decorator handles exactly one pricing adjustment.
4. Class: CreditBureauProxy: Controls access and logging for credit-bureau calls. Does not perform the actual credit lookup.
5. Class: EquifaxCreditBureau: Performs the credit lookup (mock). Does not validate input or log access.
---

#### 2. Open/Closed Principle (OCP)

> *Software entities should be open for extension, but closed for modification.*

1. Pricing decorators: To add a new pricing adjustment (e.g., "MilitaryDiscount"), you create a new class extending `PricingDecorator` : you never need to modify closed for modification classes such as `BaseMsrpPricing`, `TradeInDiscount`, or any pre-existing decorator.

2. Credit bureau providers: To switch from Equifax to a different API (e.g TransUnion), you create a new class implementing `ICreditBureau` : you never need to modify closed for modification classes such as
`CreditBureauProxy` or `EquifaxCreditBureau`.
---

#### 3. Liskov Substitution Principle (LSP)

> *Objects of a supertype shall be replaceable with objects of its subtypes without altering program correctness.*

- Every `PricingDecorator` subclass (`TradeInDiscount`, `LuxuryTax`, `DealershipMarkup`) can subtitute wherever a `PricingComponent` is expected, even if nested inside other decorators.

---

#### 4. Interface Segregation Principle (ISP)

> *Clients should not be forced to depend on interfaces they do not use.*

- `PricingComponent` has only two methods: `getPrice()` and `getDescription()`, which is exactly what pricing clients need.
  
- `ICreditBureau` has a single method: `checkCredit(String ssn)`., nothing else.
 
No class is forced to implement methods it does not need.

---

#### 5. Dependency Inversion Principle (DIP)

> *High-level modules should not depend on low-level modules. Both should depend on abstractions.*

This is the most explicitly demonstrated principle in the project:

1. Financing module: `CreditBureauProxy` is depending on `ICreditBureau` interface not on `EquifaxCreditBureau` concrete class. You can inject a mock, a TransUnion adapter, or any other implementation without touching the proxy.

2. Pricing module: `PricingDecorator` is depending on `PricingComponent` interface not on `BaseMsrpPricing` a concrete class.
---

# Enterprise Application Development – Java Code Examples
## Prepared by: Abel Tadesse | Year 5 | Enterprise Application Development

---

## Project Structure

```
src/main/java/com/abel/ead/
│
├── ch2_oop/
│   ├── classes/
│   │   ├── BankAccount.java          ← Class blueprint & objects
│   │   └── BankAccountDemo.java      ← Run this demo
│   │
│   ├── encapsulation/
│   │   ├── Employee.java             ← Private fields + validated setters
│   │   └── EncapsulationDemo.java    ← Run this demo
│   │
│   ├── inheritance/
│   │   ├── Payment.java              ← Abstract superclass
│   │   ├── CreditCardPayment.java    ← Subclass with @Override
│   │   ├── BankTransferPayment.java  ← Subclass
│   │   └── InheritanceDemo.java      ← Run this demo
│   │
│   ├── polymorphism/
│   │   └── PolymorphismDemo.java     ← Overloading + Overriding
│   │
│   ├── abstraction/
│   │   ├── ReportGenerator.java      ← Abstract class + Template Method
│   │   └── AbstractionDemo.java      ← Run this demo
│   │
│   ├── interfaces/
│   │   └── InterfaceVsAbstractDemo.java ← Interface vs Abstract class
│   │
│   └── composition/
│       └── CompositionVsInheritanceDemo.java ← Favour composition
│
├── ch4_solid/
│   ├── srp/  SrpDemo.java            ← Single Responsibility Principle
│   ├── ocp/  OcpDemo.java            ← Open/Closed Principle
│   ├── lsp/  LspDemo.java            ← Liskov Substitution Principle
│   ├── isp/  IspDemo.java            ← Interface Segregation Principle
│   └── dip/  DipDemo.java            ← Dependency Inversion Principle
│
├── ch5_patterns/
│   ├── singleton/  SingletonDemo.java        ← 3 Singleton variants
│   ├── factory/    FactoryMethodDemo.java     ← Factory Method pattern
│   ├── builder/    BuilderDemo.java           ← Builder + fluent API
│   ├── di/         DependencyInjectionDemo.java ← Constructor/Setter/Field DI
│   └── mvc/        MvcRepositoryStrategyDemo.java ← MVC+Repository+Strategy
│
└── ch6_springboot/
    └── TaskManagementApp.java        ← FULL MINI APP integrating everything
```

---

## How to Compile and Run

### Option 1: Run individual demos
```bash
# Compile a single file (from project root)
javac -d out src/main/java/com/abel/ead/ch2_oop/classes/*.java
java -cp out com.abel.ead.ch2_oop.classes.BankAccountDemo

# Or any other demo:
javac -d out src/main/java/com/abel/ead/ch4_solid/dip/*.java
java -cp out com.abel.ead.ch4_solid.dip.DipDemo
```

### Option 2: Compile and run everything
```bash
# Compile all files
find src -name "*.java" | xargs javac -d out

# Run the main integration demo
java -cp out com.abel.ead.ch6_springboot.TaskManagementApp
```

### Option 3: Use an IDE
1. Open the `src` folder as a Java project in IntelliJ IDEA or Eclipse
2. Right-click any `*Demo.java` → Run

---

## Concept Index

| Topic                   | File                              | Key Point                          |
|-------------------------|-----------------------------------|------------------------------------|
| Classes & Objects       | ch2_oop/classes/                  | Blueprint vs instance              |
| Encapsulation           | ch2_oop/encapsulation/            | Private + validated setters        |
| Inheritance             | ch2_oop/inheritance/              | extends + super() + @Override      |
| Polymorphism            | ch2_oop/polymorphism/             | Overloading vs Overriding          |
| Abstraction             | ch2_oop/abstraction/              | Abstract class + Template Method   |
| Interfaces              | ch2_oop/interfaces/               | Interface vs Abstract class        |
| Composition             | ch2_oop/composition/              | Favour composition over inheritance|
| SRP                     | ch4_solid/srp/                    | One reason to change               |
| OCP                     | ch4_solid/ocp/                    | Open to extend, closed to modify   |
| LSP                     | ch4_solid/lsp/                    | Substitutable subclasses           |
| ISP                     | ch4_solid/isp/                    | Small focused interfaces           |
| DIP                     | ch4_solid/dip/                    | Depend on abstractions             |
| Singleton               | ch5_patterns/singleton/           | One instance, global access        |
| Factory Method          | ch5_patterns/factory/             | Decouple creation from use         |
| Builder                 | ch5_patterns/builder/             | Fluent, immutable construction     |
| Dependency Injection    | ch5_patterns/di/                  | Constructor > Setter > Field       |
| MVC + Repository        | ch5_patterns/mvc/                 | Separated concerns                 |
| Full Integration        | ch6_springboot/                   | All patterns together              |

---

*Abel Tadesse | Enterprise Application Development | Year 5*

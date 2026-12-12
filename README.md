Personal Library Manager

A Java Swing desktop application for managing books and magazines using object-oriented principles.

Features
- Manage Items: Add, edit, delete, and view details for Books and Magazines.
- Borrow & Return: Track item availability and borrower names.
- Search & Sort: Filter records by ID, title, or author and sort table columns.

How to Run in two steps:
1. Open LibraryManager in IntelliJ IDEA with JDK 17+
2. Run 'com.library.Main'

Screenshots and UML
1. ![App Screenshot](docs/screenshot.png)
2. ![UML Class Diagram](docs/uml.png)

Reflection:
Building Personal Library Manager was a practical way to put object-oriented programming into practice inside a Java Swing desktop application. What was hardest for me was keeping the application state consistent across item creation, editing, deletion, borrowing, returning, searching, and sorting while updating the interface cleanly. Deciding what belonged in the data models versus the Swing UI and event handlers took trial and error, especially when handling different item types like books and magazines without duplicating code or introducing table bugs.

Through this project, I learned how to break a desktop program into smaller, single-responsibility classes and keep code easier to maintain as features grow. I also learned how to connect user actions in Java Swing to underlying records and filter or sort data reliably.

I used each OOP principle in specific parts of the project:

- Encapsulation: I kept core item fields—such as ID, title, author, availability status, and borrower details—private inside model classes and updated them through controlled methods and state changes rather than direct external manipulation.
- Inheritance: I placed shared properties and behaviors into a common base class (`LibraryItem`) so specialized classes like `Book` and `Magazine` could reuse common structure while defining their own attributes.
- Polymorphism: I worked with shared parent types and interfaces (`Borrowable` and `LibraryItem`) so collections, borrowing actions, and display or search operations could treat books and magazines uniformly while letting each class behave according to its own type.
- Abstraction: I defined clear interfaces, base contracts, and service/UI methods (such as `Borrowable`, `LibraryItem`, `Library`, and `MainFrame`) that hide internal storage and processing details so calling code interacts with straightforward operations.

Student Developer Info
- Name: Natalie Dian B. Amador
- Course & Year: BSIT - 2
- Section: G7

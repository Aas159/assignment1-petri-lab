# Author: Alikhan Azhden

# OOP (Java) Assignment 1: Petri Lab

## 1\. What the program does

Petri Lab simulates a small colony of microbes in a Petri dish. Each microbe stores its name, species, energy, size, generation, and life state. During each tick, living microbes spend energy on metabolism and microbes with enough energy divide into daughter microbes. The dish stores microbes in a fixed-size array, reports colony statistics, and removes dead microbes while preserving the order of the survivors.

## 2\. Compile and run

Requirements: Java 17 or newer.

Run these commands from the project root:

```bash
javac -d out src/\\\*.java
java -cp out Main
java -cp out PetriTests
```

`Main` runs an eight-tick simulation. `PetriTests` runs the automated checks and prints the numbers of passed and failed checks.

## 3\. Screenshots

Main simulation output:

!\[Main output](docs/screenshots/main-output.png)

Automated tests:

!\[All tests passing](docs/screenshots/tests-passing.png)

UML class diagram:

!\[UML class diagram](docs/classes.png)

## 4\. Design questions

### Why is there no setter for species, energy, and generation?

Species identifies what kind of microbe an object represents, so the program fixes it when the object is created. Energy changes only through the microbe's actions, such as eating, living, and dividing. Generation records the microbe's place in the family line and changes only when the program creates a daughter. Keeping these fields without public setters protects the class rules from arbitrary external changes.

### Why does `tick()` save `count` in `before`?

A tick must process only the microbes that were in the dish when the tick began. Division appends daughters and increases `count`. The saved value `before` keeps those new daughters from living or dividing during the same tick. They begin participating on the next tick, as required by the specification.

### One implementation bug and its fix

During testing, my first `removeDead()` version reduced `count` but did not shift the living microbes left. The cleanup test caught this because a dead microbe remained inside the active part of the array and displaced a survivor. I fixed the method with separate read and write indexes, then set every freed cell to `null`.

## 5\. AI use

ChatGPT was used to review the Java implementation and the UML class diagram. All code was compiled and tested locally.



\## Project structure



```text

assignment1-petri-lab/

├── src/

│   ├── Microbe.java

│   ├── PetriDish.java

│   ├── Main.java

│   └── PetriTests.java

├── docs/

│   ├── classes.png

│   └── screenshots/

│       ├── main-output.png

│       └── tests-passing.png

├── README.md

└── .gitignore

\## Test Results



The project was compiled and tested using Eclipse Temurin JDK 17.



\- Compilation: successful

\- Automated tests: 59 passed, 0 failed

\- Main simulation: executed successfully

\- Edge cases: tested, including a full Petri dish


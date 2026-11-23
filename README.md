# PROG2004 Assessment 2 - Theme Park Attraction and Visitor Management System

| | |
|---|---|
| **Unit** | PROG2004 Object Oriented Programming |
| **Assessment** | Assessment 2 (Portfolio / programming) |
| **Student** | Boao Du |
| **Project** | `A2-BoaoDu` |
| **Language / JDK** | Java 17 |

The system models one day of operation at a theme park. Staff operate
attractions, visitors queue for them, attractions serve visitors in cycles that
move them from the waiting line into the visit history, the park's data is backed
up to a file and restored, and several attractions run at the same time. There is
no user interface: `AssignmentTwo.main` is a scripted simulation, and the console
output is the window into the running system.

---

## 1. How to run

**In IntelliJ IDEA** - open the `A2-BoaoDu` folder as a project, make sure a JDK 17
(or later) is selected, then run `AssignmentTwo`.

**From a terminal**

```bash
javac -d out src/*.java
java -cp out AssignmentTwo
```

Running the program writes `park_backup.txt` and `park_backup_corrupt.txt` into
the working directory. Both are generated at run time and are not part of the
source.

---

## 2. Classes and how they relate

```
                    <<abstract>>
                      Person
                   /          \
              Staff            Visitor  ....implements Comparable<Visitor>
                |                  |
                |                  |  used by
                |                  v
                |            +-----------+
                |            | Attraction|  (abstract)
                |            +-----------+
                |             /          \
                |          Ride          Show
                |           |  \
                |           |   \..implements
                |           v     v
                |        <<interface>> Inspectable
                |              ^
                |              |..implements
                |           Toilet      (a facility - NOT an attraction)
                |
        performInspection(Inspectable)

  ThemePark   ->  Map<String, Attraction>     the whole park
  ParkStorage ->  save / load the park        file I/O
  AttractionRunner implements Runnable        one attraction's work, for a thread
  ConsoleLogger                               the single channel to the console
  Validation                                  reused validation rules
  ParkDataException                           one malformed line in a backup file
  TicketType                                  enum
```

| Class | Responsibility |
|---|---|
| `Person` | Abstract. Identity (numeric id), name, age. All fields private, validated on the way in, id is `final`. |
| `Staff` | A person who works at the park. Adds a job title and an inspection count. Inspects anything `Inspectable`. |
| `Visitor` | A person who visits. Adds a ticket type and a fast pass. Orderable by age; two visitors are the same person when their ids match. |
| `Attraction` | Abstract. The shared core: id, name, seats per cycle, waiting line, visit history, operator, cycle count. Owns the `runCycle()` template method. |
| `Ride` | An attraction that must be inspected for technical reasons. Runs only when somebody is waiting and it is not closed. |
| `Show` | An attraction that runs whether or not anybody is waiting. Never inspected. |
| `Inspectable` | The interface shared by a ride and a toilet: close, reopen, record a report, report status. |
| `Toilet` | A facility that is inspectable but is deliberately not an attraction. |
| `ThemePark` | Holds every attraction in a map keyed by id, reports seat counts, counts distinct visitors, keeps the park-wide tally. |
| `ParkStorage` | Writes the park to a text file and reads it back, coping with missing, unreadable and malformed data. |
| `AttractionRunner` | `Runnable`: runs one attraction's cycles on a worker thread and updates the park-wide tally. |

---

## 3. Where each object-oriented pillar is used, and why

| Pillar | Where | Why there |
|---|---|---|
| **Encapsulation** | `Person`, `Visitor`, `Attraction`, `Ride`, `Toilet` | Every field is private and can only be changed through a setter that validates. `Visitor` exposes its waiting line only as a copy (`getWaitingLineSnapshot()`), so outside code can read the park but can never put an object into an invalid state. `Person.id` is `final` because identity never changes. |
| **Inheritance** | `Staff extends Person`, `Visitor extends Person`, `Ride extends Attraction`, `Show extends Attraction` | The waiting line, the history, the operator link and the cycle counting are written **once** in `Attraction`; `Ride` and `Show` add only what makes them different. The same applies to id/name/age in `Person`. |
| **Abstraction** | `Person` and `Attraction` are abstract; `Inspectable` is an interface | There is no such thing as "a generic person" or "a generic attraction", so both classes refuse to be instantiated. `Inspectable` exposes only the operations any inspectable item can honour - no waiting line, no operator - because a toilet could never honour those. |
| **Polymorphism** | `Attraction.runCycle()` calling `specificRefusalReason()`; `Staff.performInspection(Inspectable)`; `toString()` | `runCycle()` is written once but a ride and a show behave differently, because each supplies its own refusal rule. `performInspection` accepts any `Inspectable`, so the same call inspects a ride or a toilet without `Staff` knowing which. |

---

## 4. Collections, and why each one

| Need | Collection | Justification |
|---|---|---|
| Waiting line (Part 3) | `Queue<Visitor>` backed by `LinkedList` | Visitors are served first-in-first-out and the line has no size limit. `offer`/`poll` are exactly those operations. An `ArrayList` would shift every element when the front is removed, and a `List` would let callers jump the queue by index. |
| Visit history (Part 4) | `List<Visitor>` backed by `ArrayList` | The history grows without limit during the day, keeps service order, and the same visitor may legitimately appear more than once. `contains` gives the "have we served this person?" check. |
| Ordering by age (Parts 1 and 4) | `Collections.sort` with `Visitor implements Comparable` | The natural ordering of a visitor is their age, so the visitor class itself should know it. |
| Ordering by name then ticket (Part 4) | `Collections.sort` with an explicit `Comparator` | This ordering must be independent of age. The comparator compares names first and falls back to the ticket type, which is a second, different piece of visitor information. |
| Look up an attraction by id (Part 6) | `Map<String, Attraction>` (`LinkedHashMap`) | A map associates the identifier with its attraction, so a lookup is one step instead of a search. `LinkedHashMap` also keeps registration order, so every report reads in a stable order. |
| Distinct visitors park-wide (Part 6) | `Set<Visitor>` (`HashSet`) | A set refuses duplicates, so a visitor who attended three attractions is counted once. This is exactly the opposite requirement to the attraction history, which must keep every attendance. |
| Operators to save (Part 7) | `Set<Staff>` (`LinkedHashSet`) | Each operator is saved once even when they run several attractions, in a predictable order. |

**Equality.** `Visitor.equals` and `Visitor.hashCode` both use the identifier only.
That one decision is what makes the history search, the distinct-visitor count and
the restore comparison all agree on who "the same person" is.

---

## 5. The backup file format

One record per line, values separated by `|`. A bar is used rather than a comma so
that a name containing a comma can never be mistaken for the end of a value.

```
PARK|Sunrise Adventure Park
STAFF|1001|Ava Thompson|34|Ride Operator
ATTRACTION|Ride|3001|Thunder Coaster|4|3|120|1001
ATTRACTION|Show|3002|Wattle Forest Live|30|3|25|6|1002
VISITOR|3001|QUEUE|2004|Amelia Wong|42|ADULT|true
VISITOR|3001|HISTORY|2001|Liam Chen|25|ADULT|true
```

* `ATTRACTION|Ride` carries `id, name, seats per cycle, cycles run, minimum height, operator id`.
* `ATTRACTION|Show` carries `id, name, seats per cycle, cycles run, duration, performers, operator id`.
* `VISITOR` carries `attraction id, QUEUE or HISTORY, id, name, age, ticket type, fast pass`.

One file is used for the whole park rather than one file per attraction, because a
park is one object: restoring it should be a single all-or-nothing read, and the
cross-references (an attraction's operator, a visitor's attraction) are trivial to
resolve in one pass. Visitor lines are applied only after every attraction has been
read, so the order of records in the file can never matter.

Failures are handled in `ParkStorage.load`:

| Situation | Behaviour |
|---|---|
| File does not exist | Reported clearly, `null` returned, program continues |
| File cannot be read | Reported clearly, `null` returned |
| A record is malformed | That one record is skipped with its line number and reason; the rest of the park is still restored |
| `IOException` part-way through | Reported; whatever was read is kept |
| Any outcome | try-with-resources closes the reader or writer |

---

## 6. Concurrency

`Part 8` hands two `AttractionRunner` tasks to `Executors.newFixedThreadPool(2)`,
calls `shutdown()` and then `awaitTermination(...)` so the main thread waits for
every task to finish before reporting.

Every attraction adds to the single park-wide tally in `ThemePark`, whose
`addServedSeats(int)` and `getServedSeatsParkWide()` are `synchronized`. Without
that, `servedSeatsParkWide += seats` is not one indivisible action - the value is
read, added to, and written back - so two threads could read the same old value and
one update would be lost. The program proves the tally is correct by comparing it
with a total calculated independently from every attraction's history.

---

## 7. GenAI declaration

See the submitted comments for the declaration required by the assessment brief.

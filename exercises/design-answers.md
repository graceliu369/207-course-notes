# Course notes design exercises

## Chapter 3 · Reading the account diagram

The following are declarations. The ellipses stand for method bodies, as permitted by the question.

```java
abstract class Account {
    protected double balance;

    public Account(double balance) { this.balance = balance; }
    public void deposit(double amount) { /* ... */ }
    public abstract boolean withdraw(double amount);
}

interface InterestBearing {
    void addInterest();
}

class ChequingAccount extends Account {
    private double overdraftLimit;
    public ChequingAccount(double balance) { super(balance); }
    @Override public boolean withdraw(double amount) { /* ... */ }
}

class SavingsAccount extends Account implements InterestBearing {
    private double rate;
    public SavingsAccount(double balance) { super(balance); }
    @Override public boolean withdraw(double amount) { /* ... */ }
    @Override public void addInterest() { /* ... */ }
}
```

Each concrete account passes the starting balance to its superclass. Only a savings account promises the interest-bearing operation. For the reverse exercise, see the [vehicle diagram](../plantuml/exercises/vehicles-uml-starter.puml).

## Chapter 8 · Library circulation

### 1. From the specification to objects

| Nouns in the specification | Representation and reason |
| --- | --- |
| Library, catalogue | One `Library` holds the catalogue indexed by unique number and the member index. A separate catalogue object would currently duplicate the lookup responsibility. |
| Member, librarian | `Member` holds the member number and fee balance. `Librarian` performs staff operations. The specification gives them no shared identity or behaviour that requires a common superclass. |
| Item, book, DVD, reference-only item | `Item` has two concrete kinds, `LendingItem` and `ReferenceItem`. Book and DVD are values of `Format`. Format determines the standard term of 21 or 7 days respectively. It is independent of lending eligibility, so a reference DVD is possible. |
| Loan, hold | Each has its own relationship to a member and a particular item. A loan has a due date. An item keeps its outstanding holds in arrival order. |
| Title, catalogue number, member number, late fee, week | Title and the two identifiers are attributes. A single money amount represents the fee because the specification only calls for waiving the balance. A week is a unit of duration. |

| Action in the specification | Responsible object and collaborators |
| --- | --- |
| Log in with a member number | `Library.logIn` looks up the member number and identifies the acting `Member`. |
| Borrow an item | A `LendingItem` checks availability, gets the period from `getFormat().loanDays()`, and creates the member's `Loan` with due date `today.plusDays(period)`. It records that loan as current. A `ReferenceItem` exposes no borrowing operation. |
| Place a hold | The lending item checks that it has a current loan, creates a `Hold` for the requesting member and appends it to its hold queue. |
| Add an item | A `Librarian` passes the item to `Library.addItem`. The library reads `item.getCatalogueNumber()` and inserts the item only if that number is available. |
| Waive a late fee | A `Librarian` authorizes the waiver. The target `Member` clears its own balance. |

The [library diagram](../plantuml/exercises/library-uml-starter.puml) uses inheritance for the catalogue data that all items share. The `Borrowable` interface exposes the circulation operations only where callers can use them.

### 2. Trace a hold request

1. The signed-in member supplies a catalogue number. `Library.findItem` returns the catalogue entry. A reference-only entry has no `Borrowable` interface, so the member can request a hold only on a lending item.
2. The member requests `placeHold(member)` on that item. The item checks its current loan through `isOnLoan()`. If it has no current loan, the request ends without adding a hold.
3. With a loan present, the item creates a `Hold` linked to the requesting member, appends it to the ordered queue, and returns the hold as confirmation.

For example, suppose Jo has the DVD on loan and Sam already has a hold. After Lee places a hold, the queue lists Sam first and Lee second. Jo is still the borrower and has the same due date.

I placed the current loan on the item because a hold concerns one identifiable copy. Both borrowing and placing a hold then consult the same record. A library-wide registry keyed by catalogue number would make an overdue-loan search easier, but every hold request would need a lookup in that registry. Storing an independent on-loan flag in both places would allow the two answers to diverge after a return.

### 3. Reserve a study room

**Primary actor.** A student booking a place for their group to meet.

**Preconditions.** The student is signed in and has selected a room, date and time. The selection itself does not reserve the room.

**Trigger.** The student requests a reservation for that selection.

**Success outcome.** Exactly one reservation belongs to this student for that room and time. The student receives a confirmation identifying the room, date and time.

| Step | Main success scenario |
| --- | --- |
| 1 | The student submits the selected room, date and time. |
| 2 | The system confirms that the slot is still available and reserves it for the student as one operation. |
| 3 | The system displays the confirmed room, date and time. |

**2a. Another group has taken the slot.** The system tells the student the room is unavailable and lets them choose a different slot. The existing reservation stays in place. No reservation is created for this student.

**2b. The selected time has passed before submission.** The system tells the student to choose a future time. No reservation is created.

## Chapter 9 · SOLID in Java

- **Superclass constructors and substitution.** Every subclass constructor ultimately calls a superclass constructor. This lets the parent establish an invariant such as a valid account balance. A subclass must also preserve that invariant in its overridden operations for callers to rely on the parent's contract.
- **Generics and extension.** A maximum-finding method bounded by `Comparable<T>` can order a newly added type through its `compareTo` method. The algorithm requires no new branch for that type.
- **Private fields and responsibility.** With a private fee balance, a member can centralize balance changes in its own methods. Encapsulation makes that responsibility easier to maintain. A class with only private fields can still have several unrelated reasons to change.
- **Interface references and dependency inversion.** A manager that accepts `IWorker` calls the operation it needs. A new worker implementation can be selected by the caller without editing the manager.
- **Diagnosing the report class.** Generating report content, writing a file and sending email have three independent reasons to change. Keep content generation on `Report`. Give `ReportFileWriter` and `ReportEmailer` responsibility for their respective destinations. A change to mail delivery can then leave the report's format and its file output alone.

## Chapter 10 · Where the hold rule belongs

The rule “a member may place a hold only while a copy is on loan” is a high-level policy. In the library design, `LendingItem.placeHold` enforces it by checking the current loan before adding to the queue. A unit test can construct a lending item and exercise this rule directly.

A Swing listener that reads a catalogue number from a text field handles a low-level detail. A command-line version would get the number from a different place. Both can send the same request to the library, so changing the input mechanism leaves the borrowing rules and their tests intact.

Layers also let an implementation change behind a stable interface. An application can read a file through the operating system across different storage devices. In the same way, the library's borrowing policy can be tested with an in-memory catalogue and used with a database in production.

## Chapter 11 · Following a hold through Clean Architecture

1. The controller puts the member and catalogue numbers into input data and calls the place-hold input boundary. Its `execute` method can return `void` because the result reaches the view through the presenter.
2. The interactor uses a catalogue gateway to load the member and item. After the lending item accepts the hold, the interactor saves the updated queue through the gateway. If the item rejects the hold, the interactor skips the save.
3. The interactor sends the outcome through its output boundary. The presenter translates it into a confirmation or an explanation for the view model.

The use-case layer owns the gateway and output interfaces. At startup, the main component passes a database gateway and a presenter to the interactor, then passes the interactor to the controller. To test a rejected hold, a test can pass an in-memory gateway and a recording presenter and check that the queue stays empty and that the presenter receives the rejection.

| SOLID principle | Where it appears in the hold use case |
| --- | --- |
| Single responsibility | The presenter can change the wording of a rejection while the interactor keeps the same eligibility decision. |
| Open/closed | A command-line presenter can implement the output boundary without editing the interactor. |
| Liskov substitution | An in-memory gateway must honour the same lookup and save contracts as the database gateway, including what happens when a copy is missing. |
| Interface segregation | A hold request needs lookup and queue updates. Import and reporting operations can stay off its gateway interface. |
| Dependency inversion | The interactor depends on a gateway declared by the use case. The database adapter implements that gateway. |

## Chapter 12 · Deriving the patterns from design principles

| Pattern | Design pressure and consequence |
| --- | --- |
| Simple factory | Several callers need the same construction decision. Giving it to one factory keeps changes to that decision in one place (single responsibility). The factory itself may still change when a product is added. |
| Abstract factory | A client needs a compatible family of products. Depending on a factory interface lets another family supply those products while preserving the client code (dependency inversion and open/closed). |
| Builder | A complex object has several construction steps. A builder owns the unfinished state and hands the caller a completed object, separating assembly from the product's behaviour (single responsibility). |
| Strategy | A navigator should accept a new routing algorithm without another conditional. Depending on a directions interface lets each algorithm change independently (open/closed). |
| Observer | A view model may acquire another subscriber. Publishing through a listener interface allows that subscriber to join without adding a view-specific call to the model (dependency inversion). |
| Façade | A caller needs a small set of operations from a larger subsystem. A façade gives it a focused interface and keeps knowledge of the internal collaborators in one place (interface segregation). |
| Adapter | A legacy class offers the right behaviour under a different interface. An adapter translates the caller's request and must preserve the target interface's contract so it can substitute for another implementation (Liskov substitution). |

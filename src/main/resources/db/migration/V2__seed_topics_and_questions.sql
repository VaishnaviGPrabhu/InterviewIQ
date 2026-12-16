-- Seed Topics and Technical Question Bank for InterviewIQ

INSERT INTO topics (name, slug, description) VALUES
('Java Fundamentals', 'java-fundamentals', 'Core Java syntax, JVM architecture, memory management, Strings, immutability, and concurrency basics.'),
('Object-Oriented Programming', 'oop', 'Encapsulation, inheritance, polymorphism, abstraction, SOLID principles, and interface design.'),
('Collections', 'collections', 'Java Collections Framework, List, Set, Map, HashMap internals, Comparable vs Comparator, and Streams.'),
('Exception Handling', 'exception-handling', 'Checked vs unchecked exceptions, try-with-resources, custom exceptions, and best practices.'),
('SQL', 'sql', 'Queries, joins, aggregations, subqueries, window functions, indexes, and query optimization.'),
('DBMS', 'dbms', 'Normalization, ACID properties, transactions, isolation levels, locking, and indexing internals.'),
('Data Structures and Algorithms', 'dsa', 'Arrays, linked lists, stacks, queues, trees, graphs, sorting, hashing, and complexity analysis.'),
('HTML', 'html', 'Semantic HTML5 elements, accessibility, forms, validation, and document structure.'),
('CSS', 'css', 'Box model, Flexbox, CSS Grid, specificity, responsive design, and positioning.'),
('JavaScript', 'javascript', 'Closures, event loop, promises, async/await, DOM manipulation, scope, and ES6+ features.'),
('REST APIs', 'rest-apis', 'HTTP methods, status codes, idempotency, statelessness, versioning, pagination, and security.'),
('Spring Boot', 'spring-boot', 'Dependency injection, IoC container, Spring Data JPA, Spring Security, auto-configuration, and testing.'),
('Software Engineering', 'software-engineering', 'Git workflows, unit testing, CI/CD, design patterns, clean code, and SDLC practices.'),
('Python & Data Analysis', 'python-data-analysis', 'NumPy vectorization, Pandas DataFrames, data cleaning, feature engineering, and Python internals.'),
('Statistics & Probability', 'statistics-probability', 'Distributions, hypothesis testing, p-values, bias-variance tradeoff, and Bayes theorem.'),
('Machine Learning & AI', 'machine-learning-ai', 'Supervised/unsupervised learning, regularization, evaluation metrics, neural networks, and transformers.');

-- 1. Java Fundamentals (5 questions)
INSERT INTO questions (topic_id, role, difficulty, question_text, expected_concepts, suggested_answer) VALUES
((SELECT id FROM topics WHERE slug = 'java-fundamentals'), 'JAVA_DEVELOPER', 'BEGINNER',
'Explain the difference between JDK, JRE, and JVM in Java.',
'JVM executes bytecode|JRE provides runtime libraries and JVM|JDK includes JRE plus compiler and development tools|platform independence',
'The JVM (Java Virtual Machine) is the runtime engine that executes compiled Java bytecode and provides platform independence. The JRE (Java Runtime Environment) contains the JVM along with standard class libraries needed to run Java applications. The JDK (Java Development Kit) is a superset of the JRE that adds development tools such as javac (compiler), debugger, and javadoc for building Java applications.'),

((SELECT id FROM topics WHERE slug = 'java-fundamentals'), 'JAVA_DEVELOPER', 'BEGINNER',
'Why are Strings immutable in Java, and what is the String Constant Pool?',
'String Constant Pool|heap memory savings|thread safety|security and caching hashcode|StringBuilder for mutability',
'Strings in Java are immutable because once created, their value cannot be changed. This enables the String Constant Pool inside the heap to safely share string literals and save memory. Immutability also makes Strings inherently thread-safe, protects sensitive values like database URLs or class names, and allows caching of the hashCode for fast HashMap lookups. When frequent modifications are required, StringBuilder or StringBuffer should be used.'),

((SELECT id FROM topics WHERE slug = 'java-fundamentals'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'Explain the difference between == and .equals() in Java, and why hashCode() must be overridden alongside equals().',
'reference comparison vs logical equality|equals contract|hashCode contract|HashMap and HashSet buckets|same hashCode for equal objects',
'The == operator compares object memory references (or primitive values), whereas .equals() checks logical equality between two objects. According to the Java Object contract, if two objects are equal according to equals(), they must return the same hashCode(). Overriding equals() without hashCode() breaks hash-based collections like HashMap and HashSet because equal objects could land in different buckets and fail to be retrieved.'),

((SELECT id FROM topics WHERE slug = 'java-fundamentals'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'How does Java Garbage Collection work, and what are Stack and Heap memory?',
'Stack stores method frames and local variables|Heap stores objects|GC reclaims unreachable objects|generational GC young and old|OutOfMemoryError vs StackOverflowError',
'In Java, Stack memory is thread-specific and stores method call frames, local primitives, and object references, throwing StackOverflowError when exhausted. Heap memory is shared across threads and stores all object instances. Garbage Collection automatically identifies and reclaims objects on the heap that are no longer reachable from GC roots using generational collection (Young Generation with Eden/Survivor spaces and Old Generation).'),

((SELECT id FROM topics WHERE slug = 'java-fundamentals'), 'JAVA_DEVELOPER', 'ADVANCED',
'What does the volatile keyword do in Java, and how does it differ from synchronized?',
'visibility across threads|reads and writes directly to main memory|prevents instruction reordering|does not guarantee atomicity|synchronized provides mutual exclusion and atomicity',
'The volatile keyword guarantees visibility and ordering across threads by ensuring reads and writes go directly to main memory rather than thread-local CPU caches, and by preventing compiler/CPU reordering around volatile accesses. However, volatile does not provide mutual exclusion or atomicity for compound operations like count++. The synchronized keyword provides both visibility and atomicity through monitor locking, allowing only one thread at a time inside the critical section.'),

-- 2. Object-Oriented Programming (5 questions)
((SELECT id FROM topics WHERE slug = 'oop'), 'JAVA_DEVELOPER', 'BEGINNER',
'Explain the four core pillars of Object-Oriented Programming with practical examples.',
'Encapsulation|Inheritance|Polymorphism|Abstraction|data hiding and code reuse',
'The four pillars of OOP are: (1) Encapsulation, which bundles data and methods in a class and hides internal state using private fields and controlled getters/setters; (2) Inheritance, where a subclass inherits properties and behavior from a superclass for code reuse; (3) Polymorphism, allowing one interface to represent different forms via method overriding or overloading; and (4) Abstraction, hiding implementation details behind interfaces or abstract classes.'),

((SELECT id FROM topics WHERE slug = 'oop'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'What is the difference between method overloading and method overriding?',
'compile-time vs runtime polymorphism|same class vs subclass|parameter list differs vs same signature|@Override annotation',
'Method overloading occurs within the same class when multiple methods share the same name but have different parameter lists (type, number, or order); it is resolved at compile time. Method overriding occurs when a subclass provides a specific implementation for a method already defined in its parent class with the same signature; it is resolved at runtime via dynamic method dispatch.'),

((SELECT id FROM topics WHERE slug = 'oop'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'When should you choose an abstract class over an interface in Java?',
'shared state or fields|constructors|single inheritance vs multiple interfaces|default and static methods|is-a vs can-do capability',
'Use an abstract class when closely related classes share common state (instance fields), constructors, or partial implementation in an is-a hierarchy. Use an interface to define a contract or capability (can-do) that unrelated classes can implement, especially since a class can implement multiple interfaces while only extending one abstract class. Interfaces support default and static methods for backward-compatible evolution.'),

((SELECT id FROM topics WHERE slug = 'oop'), 'SOFTWARE_DEVELOPER', 'INTERMEDIATE',
'Explain the SOLID principles in software design.',
'Single Responsibility|Open Closed|Liskov Substitution|Interface Segregation|Dependency Inversion',
'SOLID stands for five OOP design principles: Single Responsibility (a class should have one reason to change), Open/Closed (open for extension, closed for modification), Liskov Substitution (subtypes must be substitutable for their base types without breaking behavior), Interface Segregation (prefer small focused interfaces over bloated ones), and Dependency Inversion (depend on abstractions rather than concrete implementations).'),

((SELECT id FROM topics WHERE slug = 'oop'), 'JAVA_DEVELOPER', 'ADVANCED',
'Why is composition often preferred over inheritance in object-oriented design?',
'tight coupling in inheritance|fragile base class problem|runtime flexibility|has-a relationship|delegation and testability',
'Inheritance creates tight compile-time coupling between parent and child classes and can lead to the fragile base class problem when superclass changes break subclasses. Composition (a has-a relationship) delegates behavior to injected interfaces or helper objects, making dependencies explicit, swappable at runtime, easier to mock in unit tests, and compliant with Open/Closed and Dependency Inversion principles.'),

-- 3. Collections (5 questions)
((SELECT id FROM topics WHERE slug = 'collections'), 'JAVA_DEVELOPER', 'BEGINNER',
'Compare ArrayList and LinkedList in Java in terms of internal structure and performance.',
'dynamic array vs doubly linked list|O(1) random access|O(n) insertion in middle|memory overhead for node pointers',
'ArrayList is backed by a resizable array, offering O(1) random access by index and low memory overhead, though inserting or deleting in the middle requires shifting elements in O(n) time. LinkedList uses a doubly linked list where each node stores pointers to previous and next nodes, making indexed lookup O(n) and adding extra memory overhead, while insertions or deletions at known node positions or ends are O(1).'),

((SELECT id FROM topics WHERE slug = 'collections'), 'JAVA_DEVELOPER', 'BEGINNER',
'What are the differences between List, Set, and Map in the Java Collections Framework?',
'List allows duplicates and preserves order|Set stores unique elements|Map stores key-value pairs|Map does not extend Collection',
'A List is an ordered collection that allows duplicate elements and index-based access (e.g., ArrayList). A Set represents a collection of unique elements without duplicates (e.g., HashSet, TreeSet). A Map stores key-value pairs where keys must be unique and each key maps to at most one value (e.g., HashMap); technically, Map is part of the Collections Framework but does not extend the Collection interface.'),

((SELECT id FROM topics WHERE slug = 'collections'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'Explain how HashMap works internally in Java 8 and later.',
'hashing and bucket array|equals and hashCode|hash collisions|linked list converts to balanced red-black tree|load factor and resizing',
'HashMap stores entries in an array of buckets. On put(key, value), it computes the hash of the key to locate a bucket index. If a collision occurs, entries in that bucket are stored as a linked list, and in Java 8+, once a bucket exceeds the treeify threshold (8 nodes) and table capacity is at least 64, it converts to a balanced red-black tree for O(log n) worst-case lookup. When size exceeds capacity * load factor (default 0.75), the array resizes and rehashes entries.'),

((SELECT id FROM topics WHERE slug = 'collections'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'What is the difference between Comparable and Comparator in Java?',
'natural ordering vs custom ordering|compareTo vs compare|java.lang vs java.util|single vs multiple sorting strategies',
'Comparable is implemented by the domain class itself via compareTo(T o) to define a single natural ordering (e.g., sorting Users by ID). Comparator is an external strategy interface in java.util using compare(T o1, T o2), allowing multiple custom sorting rules (such as sorting by score, name, or date) without modifying the target class.'),

((SELECT id FROM topics WHERE slug = 'collections'), 'JAVA_DEVELOPER', 'ADVANCED',
'How does ConcurrentHashMap achieve thread safety without locking the entire map?',
'bucket-level locking and CAS|Java 8 node synchronization|no ConcurrentModificationException on iterators|null keys and values disallowed',
'In Java 8+, ConcurrentHashMap avoids a single global lock by using lock-free Compare-And-Swap (CAS) operations for empty bucket insertions and synchronized locking only on the head node of an occupied bucket during writes. Reads are generally lock-free via volatile references. It uses weakly consistent iterators instead of throwing ConcurrentModificationException, and disallows null keys and null values to avoid ambiguity in concurrent lookups.'),

-- 4. Exception Handling (5 questions)
((SELECT id FROM topics WHERE slug = 'exception-handling'), 'JAVA_DEVELOPER', 'BEGINNER',
'What is the difference between checked and unchecked exceptions in Java?',
'compile-time checking vs runtime|Exception vs RuntimeException|throws or try-catch required|programming bugs vs recoverable conditions',
'Checked exceptions extend Exception (excluding RuntimeException) and are verified at compile time; methods must either handle them with try-catch or declare them with throws (e.g., IOException, SQLException). Unchecked exceptions extend RuntimeException (e.g., NullPointerException, IllegalArgumentException) and are not checked at compile time, typically representing programming errors or invalid states.'),

((SELECT id FROM topics WHERE slug = 'exception-handling'), 'JAVA_DEVELOPER', 'BEGINNER',
'Explain the purpose of try, catch, and finally blocks, and when finally might not execute.',
'try encloses risky code|catch handles specific exceptions|finally runs cleanup code|System.exit or JVM crash',
'The try block wraps code that may throw an exception, catch handles matching exception types, and finally executes cleanup logic (such as closing resources) regardless of whether an exception occurred. The finally block only fails to run if the JVM terminates abruptly (e.g., via System.exit()), suffers a fatal crash, or a daemon thread is terminated.'),

((SELECT id FROM topics WHERE slug = 'exception-handling'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'How does try-with-resources work and what interface must resources implement?',
'AutoCloseable interface|automatic resource closing|prevents resource leaks|suppressed exceptions',
'try-with-resources automatically closes any resource declared inside the try(...) header once the block exits, whether normally or via an exception, preventing leaks like unclosed database connections or file streams. Every declared resource must implement java.lang.AutoCloseable (or Closeable). If both the try block and close() throw exceptions, the close() exception is attached as a suppressed exception rather than masking the primary error.'),

((SELECT id FROM topics WHERE slug = 'exception-handling'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'What is the difference between throw and throws in Java?',
'throw explicitly throws an instance|throws declares potential exceptions in method signature|used inside method body vs method declaration',
'throw is used inside a method or block to explicitly raise a single exception instance (e.g., throw new IllegalArgumentException("Invalid id")). throws is used in a method signature to declare the checked exceptions that the method might propagate to its caller (e.g., public void readFile() throws IOException).'),

((SELECT id FROM topics WHERE slug = 'exception-handling'), 'JAVA_DEVELOPER', 'ADVANCED',
'What are best practices for exception handling in a Spring Boot REST API?',
'global exception handler with @RestControllerAdvice|specific custom exceptions|never swallow exceptions|meaningful HTTP status codes|hide internal stack traces from clients',
'In a Spring Boot REST API, define domain-specific exceptions (like ResourceNotFoundException) and handle them centrally using @RestControllerAdvice and @ExceptionHandler. Log full stack traces server-side, never swallow exceptions in empty catch blocks, map errors to accurate HTTP status codes (400, 401, 403, 404, 409, 500), and return safe, structured JSON error responses without exposing sensitive stack traces or SQL details to clients.'),

-- 5. SQL (5 questions)
((SELECT id FROM topics WHERE slug = 'sql'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'Explain the difference between INNER JOIN, LEFT JOIN, and RIGHT JOIN in SQL.',
'matching rows in both tables|LEFT JOIN keeps all left rows with NULLs|RIGHT JOIN keeps all right rows',
'INNER JOIN returns only rows that have matching keys in both tables. LEFT JOIN returns all rows from the left table along with matching rows from the right table, filling unmatched right columns with NULL. RIGHT JOIN does the opposite, preserving all rows from the right table and filling unmatched left columns with NULL.'),

((SELECT id FROM topics WHERE slug = 'sql'), 'DATA_SCIENTIST', 'BEGINNER',
'What is the difference between the WHERE and HAVING clauses in SQL?',
'WHERE filters rows before grouping|HAVING filters groups after GROUP BY|aggregate functions allowed in HAVING',
'WHERE filters individual rows before any grouping or aggregation occurs and cannot reference aggregate functions like COUNT() or AVG(). HAVING filters grouped results after GROUP BY is applied, making it the right place for conditions on aggregated values such as HAVING AVG(score) < 6.0.'),

((SELECT id FROM topics WHERE slug = 'sql'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'How do you find the second highest salary or score in SQL without using vendor-specific shortcuts?',
'subquery with MAX|WHERE value < MAX|DISTINCT with ORDER BY and LIMIT OFFSET|DENSE_RANK window function',
'A portable SQL approach uses a subquery: SELECT MAX(score) FROM results WHERE score < (SELECT MAX(score) FROM results). Alternatively, using window functions with DENSE_RANK() OVER (ORDER BY score DESC) handles ties cleanly by filtering where dense_rank = 2, or ORDER BY DISTINCT score DESC LIMIT 1 OFFSET 1 in PostgreSQL.'),

((SELECT id FROM topics WHERE slug = 'sql'), 'DATA_SCIENTIST', 'INTERMEDIATE',
'Explain SQL window functions such as ROW_NUMBER, RANK, and DENSE_RANK.',
'OVER clause|does not collapse rows like GROUP BY|PARTITION BY|ties handling between RANK and DENSE_RANK',
'Window functions perform calculations across a set of related rows defined by an OVER (PARTITION BY ... ORDER BY ...) clause without collapsing rows into a single summary row like GROUP BY does. ROW_NUMBER assigns unique sequential numbers; RANK leaves gaps after ties (1, 1, 3); and DENSE_RANK assigns consecutive ranks without gaps after ties (1, 1, 2).'),

((SELECT id FROM topics WHERE slug = 'sql'), 'JAVA_DEVELOPER', 'ADVANCED',
'How would you diagnose and optimize a slow SQL query in PostgreSQL?',
'EXPLAIN ANALYZE|sequential scan vs index scan|composite indexes|avoid SELECT *|N+1 query problem',
'Start by running EXPLAIN ANALYZE to inspect the actual execution plan, row estimates, and time spent per step. Look for expensive Sequential Scans on large tables, missing indexes on JOIN or WHERE columns, or inefficient sorting. Optimize by adding targeted or composite indexes, selecting only needed columns instead of SELECT *, avoiding functions on indexed columns in WHERE clauses, and resolving N+1 queries using joins or batch fetches.'),

-- 6. DBMS (5 questions)
((SELECT id FROM topics WHERE slug = 'dbms'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'What is database normalization, and explain 1NF, 2NF, and 3NF.',
'reduce redundancy and anomalies|1NF atomic values|2NF no partial dependency|3NF no transitive dependency',
'Database normalization structures tables to minimize data redundancy and update/insert/delete anomalies. First Normal Form (1NF) requires atomic column values and no repeating groups. Second Normal Form (2NF) requires 1NF plus all non-key attributes depend on the entire primary key (no partial dependencies). Third Normal Form (3NF) requires 2NF plus no transitive dependencies between non-key columns.'),

((SELECT id FROM topics WHERE slug = 'dbms'), 'JAVA_DEVELOPER', 'BEGINNER',
'Explain the ACID properties of database transactions.',
'Atomicity all or nothing|Consistency valid state and constraints|Isolation concurrent transactions|Durability persisted after commit',
'ACID guarantees reliable transaction processing: Atomicity ensures all operations in a transaction succeed together or roll back completely; Consistency ensures transactions move the database from one valid constraint-compliant state to another; Isolation ensures concurrent transactions do not interfere with each other; and Durability guarantees committed changes survive crashes via write-ahead logs.'),

((SELECT id FROM topics WHERE slug = 'dbms'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'What are database indexes, how do B-Tree indexes work, and what are their trade-offs?',
'faster SELECT lookups|B-Tree balanced structure|slower INSERT UPDATE DELETE|extra disk storage',
'A database index is a data structure—most commonly a balanced B-Tree—that maps column values to row locations, speeding up WHERE, JOIN, and ORDER BY queries from full table scans to O(log n) lookups. The trade-off is extra storage space and slower INSERT, UPDATE, and DELETE operations because every write must also update the affected indexes.'),

((SELECT id FROM topics WHERE slug = 'dbms'), 'SOFTWARE_DEVELOPER', 'INTERMEDIATE',
'Explain transaction isolation levels and phenomena like dirty reads and phantom reads.',
'dirty read|non-repeatable read|phantom read|READ COMMITTED|REPEATABLE READ|SERIALIZABLE',
'Concurrency anomalies include dirty reads (reading uncommitted changes), non-repeatable reads (same row returns different values on re-read), and phantom reads (new matching rows appear on re-query). SQL defines four isolation levels trading consistency for throughput: READ UNCOMMITTED, READ COMMITTED (PostgreSQL default, prevents dirty reads), REPEATABLE READ (prevents non-repeatable reads), and SERIALIZABLE (strictest, prevents phantom reads).'),

((SELECT id FROM topics WHERE slug = 'dbms'), 'JAVA_DEVELOPER', 'ADVANCED',
'Compare optimistic locking and pessimistic locking in database systems.',
'version column in optimistic|SELECT FOR UPDATE in pessimistic|low contention vs high contention|OptimisticLockException',
'Optimistic locking assumes conflicts are rare; it checks a version or timestamp column at update time (e.g., JPA @Version) and fails if another transaction modified the row concurrently, avoiding long-held database locks. Pessimistic locking acquires explicit row locks (e.g., SELECT ... FOR UPDATE) while reading, preventing concurrent writes at the cost of reduced concurrency and deadlock risk under high contention.'),

-- 7. Data Structures and Algorithms (5 questions)
((SELECT id FROM topics WHERE slug = 'dsa'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'What is Big-O notation, and why do we analyze time and space complexity?',
'asymptotic upper bound|growth rate with input size n|time vs memory trade-offs|O(1) O(log n) O(n) O(n log n)',
'Big-O notation describes the asymptotic upper bound of an algorithm''s growth rate in runtime or memory usage as input size n grows large, ignoring hardware differences and constant factors. It helps developers compare solutions objectively—for example preferring an O(n log n) or O(n) approach over O(n^2) when inputs scale.'),

((SELECT id FROM topics WHERE slug = 'dsa'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'Compare Stack and Queue data structures and give real-world software use cases for each.',
'LIFO vs FIFO|push and pop|enqueue and dequeue|call stack or undo vs task queue or BFS',
'A Stack follows Last-In, First-Out (LIFO) ordering with push and pop at one end, commonly used for function call stacks, expression parsing, and undo features. A Queue follows First-In, First-Out (FIFO) ordering with enqueue at the rear and dequeue at the front, used in job scheduling, request buffering, and Breadth-First Search (BFS).'),

((SELECT id FROM topics WHERE slug = 'dsa'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'How would you solve the Two Sum problem efficiently, and what is its complexity?',
'HashMap complement lookup|target minus current|single pass O(n) time|O(n) space',
'Instead of a brute-force nested loop taking O(n^2) time, iterate through the array once while storing each seen value and its index in a HashMap. For each element x, check whether (target - x) already exists in the map. This finds the matching pair in O(n) average time and O(n) extra space.'),

((SELECT id FROM topics WHERE slug = 'dsa'), 'SOFTWARE_DEVELOPER', 'INTERMEDIATE',
'Compare Breadth-First Search (BFS) and Depth-First Search (DFS) for graph and tree traversal.',
'BFS uses Queue level by level|DFS uses Stack or recursion|shortest path in unweighted graph|cycle detection and topological sort',
'BFS explores neighbors level by level using a Queue, making it ideal for finding the shortest path in an unweighted graph. DFS explores as deep as possible along each branch before backtracking using recursion or a Stack, making it well suited for topological sorting, cycle detection, and connected-component exploration. Both run in O(V + E) time.'),

((SELECT id FROM topics WHERE slug = 'dsa'), 'AI_ML_ENGINEER', 'ADVANCED',
'Explain how a Min-Heap / Priority Queue works and how it solves Top-K problems efficiently.',
'complete binary tree|heap property O(log n) insert and extract|size K min-heap|O(n log k) time complexity',
'A Min-Heap is a complete binary tree where every parent node is smaller than or equal to its children, supporting O(1) peek of the minimum and O(log n) insert/extract-min. To find the Top-K largest elements in a stream of n items without sorting everything in O(n log n), maintain a Min-Heap of size K: insert each element and pop the minimum whenever size exceeds K, yielding O(n log k) time and O(k) space.'),

-- 8. HTML (5 questions)
((SELECT id FROM topics WHERE slug = 'html'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'What is semantic HTML, and why does it matter for accessibility and SEO?',
'meaningful tags like header nav main article|screen readers|search engine indexing|cleaner maintainability',
'Semantic HTML uses tags that clearly describe their role and content—such as <header>, <nav>, <main>, <article>, <section>, and <footer>—instead of generic <div> elements everywhere. This improves accessibility for screen readers and keyboard navigation, helps search engines understand page hierarchy for SEO, and makes markup easier to maintain.'),

((SELECT id FROM topics WHERE slug = 'html'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'Explain the difference between block-level and inline HTML elements.',
'starts on a new line vs flows inline|full available width vs content width|div p vs span a',
'Block-level elements (such as <div>, <p>, <section>, and <h1>) start on a new line and stretch to fill the full available width of their container, accepting width, height, and vertical margins. Inline elements (such as <span>, <a>, and <strong>) flow within text on the same line, only take up the width of their content, and ignore top/bottom width and height settings.'),

((SELECT id FROM topics WHERE slug = 'html'), 'SOFTWARE_DEVELOPER', 'INTERMEDIATE',
'How do you make HTML forms accessible and validate user input properly?',
'label for attribute|semantic input types|required minlength pattern|ARIA attributes|server-side validation still required',
'Associate every input with a <label for="..."> element, use semantic input types (email, number, password), group related controls with <fieldset> and <legend>, and use aria-describedby or aria-live for error announcements. Built-in attributes like required, minlength, and pattern provide instant client feedback, though server-side validation is always mandatory for security.'),

((SELECT id FROM topics WHERE slug = 'html'), 'SOFTWARE_DEVELOPER', 'INTERMEDIATE',
'What is the difference between defer and async attributes on a <script> tag?',
'HTML parsing continues without blocking|async executes immediately when downloaded|defer executes in order after HTML parsed',
'By default, a <script> tag pauses HTML parsing while downloading and executing. Both async and defer download the script in parallel without blocking parsing. However, async executes the script immediately as soon as it finishes downloading (in unpredictable order), whereas defer preserves script order and executes after the HTML document is fully parsed before DOMContentLoaded.'),

((SELECT id FROM topics WHERE slug = 'html'), 'SOFTWARE_DEVELOPER', 'ADVANCED',
'What is the Critical Rendering Path in browsers, and how does HTML structure impact performance?',
'DOM and CSSOM construction|render tree|layout and paint|render-blocking CSS and JS|minimize DOM depth',
'The Critical Rendering Path is the sequence browsers follow to convert HTML, CSS, and JS into pixels: parsing HTML into the DOM, parsing CSS into the CSSOM, combining them into a Render Tree, computing Layout, and Painting. Deeply nested DOM trees, unoptimized images without width/height attributes (causing layout shifts), and render-blocking scripts in <head> delay First Contentful Paint.'),

-- 9. CSS (5 questions)
((SELECT id FROM topics WHERE slug = 'css'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'Explain the CSS Box Model and the effect of box-sizing: border-box.',
'content padding border margin|content-box adds padding and border|border-box includes padding and border in width',
'Every CSS element is modeled as a rectangular box with four layers from inside out: content, padding, border, and margin. By default (content-box), width and height apply only to the content area, so padding and borders expand the rendered size. Setting box-sizing: border-box includes padding and border within the declared width and height, making responsive layouts much more predictable.'),

((SELECT id FROM topics WHERE slug = 'css'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'How does CSS specificity work when multiple rules target the same element?',
'inline styles|ID selectors|class attribute pseudo-class|element selectors|!important overrides',
'CSS specificity resolves conflicting rules using a weight hierarchy from highest to lowest: inline styles, ID selectors (#id), class/attribute/pseudo-class selectors (.class, :hover), and type/element selectors (div, p). When specificity is equal, the rule appearing later in the stylesheet wins. Avoid !important except as a last resort because it breaks maintainability.'),

((SELECT id FROM topics WHERE slug = 'css'), 'SOFTWARE_DEVELOPER', 'INTERMEDIATE',
'Compare CSS Flexbox and CSS Grid, and explain when to use each.',
'1D vs 2D layout|Flexbox row or column|Grid rows and columns simultaneously|gap and alignment',
'Flexbox is designed for one-dimensional layouts—arranging items along a single row or column, such as navigation bars, button groups, or card headers. CSS Grid is designed for two-dimensional layouts—controlling both rows and columns simultaneously, such as dashboard card grids or full page skeletons. They often work best together: Grid for page layout and Flexbox inside individual components.'),

((SELECT id FROM topics WHERE slug = 'css'), 'SOFTWARE_DEVELOPER', 'INTERMEDIATE',
'Explain the different CSS position values: static, relative, absolute, fixed, and sticky.',
'static normal flow|relative offset from normal position|absolute positioned to nearest non-static ancestor|fixed relative to viewport|sticky hybrid scroll',
'static is the default normal document flow. relative keeps the element in normal flow while allowing offsets and creating a positioning context for children. absolute removes the element from normal flow and positions it relative to its nearest positioned ancestor. fixed locks an element relative to the browser viewport during scrolling. sticky behaves like relative until a scroll threshold is crossed, then sticks like fixed within its container.'),

((SELECT id FROM topics WHERE slug = 'css'), 'SOFTWARE_DEVELOPER', 'ADVANCED',
'How do you design a responsive CSS architecture using custom properties and mobile-first media queries?',
'CSS variables :root|min-width mobile-first media queries|fluid typography and clamp|design tokens',
'Start by defining design tokens (colors, spacing, radii, typography) as CSS custom properties in :root for consistent theming. Write base styles for small mobile screens first, then layer progressive enhancements using min-width media queries (e.g., @media (min-width: 768px)) alongside modern responsive units like rem, %, fr, minmax(), and clamp() to minimize layout overrides.'),

-- 10. JavaScript (5 questions)
((SELECT id FROM topics WHERE slug = 'javascript'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'What are the differences between var, let, and const in JavaScript?',
'function scope vs block scope|hoisting and temporal dead zone|const prevents reassignment|mutating const objects',
'var is function-scoped, hoisted and initialized as undefined, and allows redeclaration, which can cause subtle bugs. let and const are block-scoped and sit in the Temporal Dead Zone before declaration. let allows reassignment, whereas const prevents reassigning the variable binding itself (though properties inside a const object or array can still be mutated).'),

((SELECT id FROM topics WHERE slug = 'javascript'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'Explain the difference between == and === in JavaScript.',
'loose equality type coercion|strict equality checks value and type|prefer === to avoid coercion bugs',
'The == operator performs loose equality with automatic type coercion before comparison (e.g., "5" == 5 evaluates to true), which can yield unexpected results. The === operator performs strict equality, checking both value and data type without coercion ("5" === 5 is false), and is recommended by default.'),

((SELECT id FROM topics WHERE slug = 'javascript'), 'SOFTWARE_DEVELOPER', 'INTERMEDIATE',
'What is a closure in JavaScript, and give a practical example of how it is used.',
'function remembers lexical scope|outer variables preserved|private state encapsulation|event handlers or debouncing',
'A closure is formed when an inner function retains access to variables from its outer lexical scope even after the outer function has finished executing. Closures are practically used for encapsulating private state, creating function factories, memoization, and implementing utilities like debounce/throttle timers in UI event handlers.'),

((SELECT id FROM topics WHERE slug = 'javascript'), 'SOFTWARE_DEVELOPER', 'INTERMEDIATE',
'Explain Promises and async/await in JavaScript, including how errors are handled.',
'pending fulfilled rejected states|async returns Promise|await pauses async function|try-catch for error handling|Promise.all',
'A Promise represents the eventual completion or failure of an asynchronous operation with three states: pending, fulfilled, and rejected. async/await provides cleaner synchronous-looking syntax over Promises: an async function always returns a Promise, await suspends execution until a Promise settles, and errors are caught cleanly using try-catch blocks (or .catch() on Promises).'),

((SELECT id FROM topics WHERE slug = 'javascript'), 'SOFTWARE_DEVELOPER', 'ADVANCED',
'Explain the JavaScript Event Loop, Call Stack, Microtask Queue, and Macrotask Queue.',
'single-threaded call stack|Web APIs|microtasks Promise callbacks run before macrotasks|setTimeout is macrotask|UI rendering',
'JavaScript executes synchronously on a single Call Stack. Asynchronous operations like fetch or setTimeout are delegated to browser Web APIs. Once ready, callbacks enter either the Microtask Queue (Promise .then/.catch, queueMicrotask) or the Macrotask/Task Queue (setTimeout, DOM events). Whenever the Call Stack clears, the Event Loop drains the entire Microtask Queue before taking the next Macrotask and rendering UI updates.'),

-- 11. REST APIs (5 questions)
((SELECT id FROM topics WHERE slug = 'rest-apis'), 'JAVA_DEVELOPER', 'BEGINNER',
'Explain the purpose of common HTTP methods (GET, POST, PUT, PATCH, DELETE) and idempotency.',
'GET read|POST create non-idempotent|PUT full replace idempotent|PATCH partial update|DELETE remove idempotent',
'GET retrieves resources safely without side effects. POST creates a new resource and is not idempotent (repeating it can create duplicates). PUT replaces an entire resource at a known URI and is idempotent. PATCH applies partial updates. DELETE removes a resource and is idempotent—calling DELETE multiple times leaves the system in the same deleted state.'),

((SELECT id FROM topics WHERE slug = 'rest-apis'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'Which HTTP status codes should a REST API return for common success and error scenarios?',
'200 OK|201 Created|204 No Content|400 Bad Request|401 Unauthorized|403 Forbidden|404 Not Found|500 Internal Server Error',
'Use 200 OK for successful reads/updates, 201 Created when a new resource is created, and 204 No Content for successful deletes without a body. For client errors, use 400 Bad Request (validation failure), 401 Unauthorized (missing or invalid authentication), 403 Forbidden (authenticated but lacks permission), 404 Not Found, and 409 Conflict (duplicate record or state conflict). Use 500 Internal Server Error for unexpected server failures.'),

((SELECT id FROM topics WHERE slug = 'rest-apis'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'What does statelessness mean in REST API design, and why is it important?',
'server stores no client session state between requests|every request contains all auth and context|horizontal scaling',
'Statelessness means each HTTP request from a client must contain all information needed for the server to understand and authenticate it, rather than relying on server-side conversational state in memory. This simplifies server logic, improves reliability, and allows requests to be load-balanced across multiple server instances easily.'),

((SELECT id FROM topics WHERE slug = 'rest-apis'), 'SOFTWARE_DEVELOPER', 'INTERMEDIATE',
'Why should REST APIs use DTOs instead of returning database entities directly?',
'prevent over-exposure of sensitive fields|decouple API contract from DB schema|prevent lazy-loading serialization issues|input validation',
'Returning JPA entities directly can accidentally expose sensitive columns like password hashes, trigger circular JSON references or Hibernate LazyInitializationException, and tightly couple your public API contract to internal database tables. Dedicated DTOs let you validate input cleanly, shape exact payloads, and evolve database tables safely without breaking API clients.'),

((SELECT id FROM topics WHERE slug = 'rest-apis'), 'JAVA_DEVELOPER', 'ADVANCED',
'How do you design pagination, filtering, and consistent error responses in a production REST API?',
'page size sort parameters|totalElements and totalPages metadata|query parameters for filtering|standardized error JSON timestamp status message details',
'For list endpoints, support query parameters like ?page=0&size=20&sort=createdAt,desc alongside filter parameters (e.g., ?role=JAVA_DEVELOPER), returning paginated metadata (items, page, totalPages, totalItems). For errors, standardize a single JSON envelope containing timestamp, status, error, message, path, and field-level validation errors so frontend clients can parse failures uniformly.'),

-- 12. Spring Boot (5 questions)
((SELECT id FROM topics WHERE slug = 'spring-boot'), 'JAVA_DEVELOPER', 'BEGINNER',
'What is Dependency Injection and how does the Spring IoC container manage beans?',
'Inversion of Control|constructor injection|@Component @Service @Repository|ApplicationContext manages lifecycle',
'Inversion of Control (IoC) shifts object creation and wiring from application code to the Spring container (ApplicationContext). Spring discovers components via annotations like @Service, @Repository, and @RestController, instantiates them as beans, and injects dependencies—preferably through constructor injection, which guarantees required dependencies are non-null and makes classes easy to test without Spring.'),

((SELECT id FROM topics WHERE slug = 'spring-boot'), 'JAVA_DEVELOPER', 'BEGINNER',
'Explain the difference between @Component, @Service, @Repository, and @RestController.',
'@Component generic bean|@Service business logic|@Repository persistence and exception translation|@RestController combines @Controller and @ResponseBody',
'All four are Spring stereotype annotations registered as beans during component scanning. @Component is the generic stereotype; @Service marks the business logic layer; @Repository marks data access components and enables automatic translation of database exceptions into Spring DataAccessException; and @RestController combines @Controller and @ResponseBody to serialize return objects directly to JSON.'),

((SELECT id FROM topics WHERE slug = 'spring-boot'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'How does Spring Boot auto-configuration work, and what does @SpringBootApplication include?',
'@SpringBootConfiguration|@EnableAutoConfiguration|@ComponentScan|classpath conditional beans|application.yml overrides',
'@SpringBootApplication is a meta-annotation combining @SpringBootConfiguration, @EnableAutoConfiguration, and @ComponentScan. Auto-configuration inspects the classpath and existing beans using @Conditional annotations (such as @ConditionalOnClass and @ConditionalOnMissingBean) to automatically configure components like DataSource, DispatcherServlet, and Security—which you can customize via application.yml or custom beans.'),

((SELECT id FROM topics WHERE slug = 'spring-boot'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'What is the N+1 query problem in Spring Data JPA / Hibernate, and how do you fix it?',
'lazy loading triggers 1 query plus N child queries|JOIN FETCH|@EntityGraph|batch fetching',
'The N+1 problem happens when fetching N parent entities executes 1 query, and then accessing a lazy-loaded child relationship for each parent fires N additional SQL queries. It can be solved using JPQL JOIN FETCH, @EntityGraph on repository methods, or configuring hibernate.default_batch_fetch_size so related entities are loaded in a single or bounded set of queries.'),

((SELECT id FROM topics WHERE slug = 'spring-boot'), 'JAVA_DEVELOPER', 'ADVANCED',
'How does Spring Security process an incoming HTTP request and authenticate users?',
'SecurityFilterChain|DelegatingFilterProxy|AuthenticationManager|UserDetailsService|BCryptPasswordEncoder|SecurityContextHolder',
'Incoming requests pass through the Spring Security filter chain before reaching controllers. For authentication, AuthenticationManager delegates to an AuthenticationProvider (such as DaoAuthenticationProvider), which loads user data via UserDetailsService and verifies passwords using PasswordEncoder (BCrypt). Once authenticated, the Authentication object is stored in SecurityContextHolder (and persisted in HttpSession for session-based auth) and checked against authorization rules.'),

-- 13. Software Engineering (5 questions)
((SELECT id FROM topics WHERE slug = 'software-engineering'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'Explain the difference between git merge and git rebase, and when to use each.',
'merge preserves commit history with merge commit|rebase replays commits linearly|never rebase shared public branches',
'git merge combines two branches by creating a new merge commit, preserving exact chronological history and context. git rebase moves or replays feature branch commits onto the tip of another branch, producing a clean linear history. Rebase is great for cleaning up local feature branches before a pull request, whereas merge should be used on shared branches to avoid rewriting public history.'),

((SELECT id FROM topics WHERE slug = 'software-engineering'), 'SOFTWARE_DEVELOPER', 'BEGINNER',
'What is the difference between unit testing and integration testing?',
'unit tests isolate single class with mocks|integration tests verify components working together|fast feedback vs realistic wiring|JUnit and Mockito',
'Unit tests verify a single class or method in isolation by replacing collaborators (such as databases or external APIs) with mocks using frameworks like JUnit 5 and Mockito, giving millisecond feedback. Integration tests verify that multiple layers—such as controllers, services, security, and database migrations—work properly together.'),

((SELECT id FROM topics WHERE slug = 'software-engineering'), 'SOFTWARE_DEVELOPER', 'INTERMEDIATE',
'How do mocks and stubs work in Mockito, and what does verify() check?',
'@Mock and @InjectMocks|when().thenReturn() stubbing|verify() checks interactions|decoupled fast unit tests',
'In Mockito, @Mock creates a simulated dependency and @InjectMocks injects those mocks into the class under test. Stubbing (when(repo.findById(1L)).thenReturn(...)) defines controlled return values for specific inputs. verify() asserts that expected interactions occurred on a mock (such as confirming save() was called once and never called when validation failed).'),

((SELECT id FROM topics WHERE slug = 'software-engineering'), 'JAVA_DEVELOPER', 'INTERMEDIATE',
'Explain the Factory and Strategy design patterns with practical backend examples.',
'Factory encapsulates object creation|Strategy swaps algorithms at runtime|Open Closed principle|AnswerEvaluator strategy example',
'The Factory pattern centralizes object creation logic so callers do not hardcode concrete classes. The Strategy pattern defines a family of interchangeable algorithms behind a common interface—for example, an AnswerEvaluator interface with RuleBasedAnswerEvaluator and GeminiAnswerEvaluator implementations—allowing the system to swap evaluation logic without modifying interview services.'),

((SELECT id FROM topics WHERE slug = 'software-engineering'), 'SOFTWARE_DEVELOPER', 'ADVANCED',
'What makes a REST backend maintainable and production-ready for a team environment?',
'layered architecture|automated CI tests|database migrations like Flyway|environment-based secrets|structured logging and validation',
'A production-ready backend enforces clean layered separation (Controller, Service, Repository), input validation with consistent error handling, version-controlled database migrations (Flyway), externalized credentials via environment variables, meaningful unit and integration tests, clear API documentation, and structured logging without leaking sensitive data.'),

-- 14. Python & Data Analysis (5 questions for Data Scientist / AI-ML)
((SELECT id FROM topics WHERE slug = 'python-data-analysis'), 'DATA_SCIENTIST', 'BEGINNER',
'Why is NumPy vectorization much faster than standard Python for-loops for numerical computing?',
'contiguous typed memory|C-level execution|avoids Python type checking overhead|SIMD and broadcasting',
'Standard Python lists store pointers to boxed Python objects and loops incur per-element dynamic type checking and interpreter overhead. NumPy arrays store homogeneous data in contiguous C memory blocks, allowing vectorized operations to execute compiled C loops and CPU SIMD instructions across whole arrays, along with concise broadcasting rules.'),

((SELECT id FROM topics WHERE slug = 'python-data-analysis'), 'DATA_SCIENTIST', 'BEGINNER',
'Explain the difference between loc and iloc in Pandas DataFrames.',
'loc is label-based|iloc is integer position-based|inclusive vs exclusive end slicing',
'In Pandas, loc selects rows and columns by explicit index and column labels, and slice endpoints are inclusive (e.g., df.loc[0:2, "score"]). iloc selects strictly by zero-based integer positions, following standard Python slicing where the stop index is exclusive (e.g., df.iloc[0:3, 0:2]).'),

((SELECT id FROM topics WHERE slug = 'python-data-analysis'), 'DATA_SCIENTIST', 'INTERMEDIATE',
'How should you handle missing values and outliers during exploratory data analysis?',
'check missingness mechanism|imputation mean median mode|drop high-missing columns|IQR or z-score for outliers|avoid data leakage by fitting on train only',
'First inspect why values are missing (MCAR, MAR, MNAR) and how widespread they are. Depending on domain impact, either drop rows/columns with excessive missingness or impute using median (robust to skew), mean, mode, or model-based imputation—and add a missingness indicator if informative. For outliers, investigate data errors vs true extreme events using IQR or robust scaling, and always fit imputation/scaling statistics on training data only to prevent data leakage.'),

((SELECT id FROM topics WHERE slug = 'python-data-analysis'), 'AI_ML_ENGINEER', 'INTERMEDIATE',
'What is data leakage in feature engineering, and how do scikit-learn Pipelines prevent it?',
'test information leaks into training|fit scaler or imputer only on train split|Pipeline encapsulates preprocessing inside cross-validation',
'Data leakage occurs when information from validation/test sets or future target outcomes influences training features (e.g., scaling or imputing using the entire dataset before splitting), leading to artificially inflated evaluation metrics. Wrapping preprocessing steps and the estimator inside a scikit-learn Pipeline ensures fit() runs strictly on each training fold during cross-validation.'),

((SELECT id FROM topics WHERE slug = 'python-data-analysis'), 'DATA_SCIENTIST', 'ADVANCED',
'How do you handle severe class imbalance when preparing tabular data for modeling?',
'avoid accuracy trap|precision recall F1 PR-AUC|class weights|stratified splitting|SMOTE inside CV folds only',
'With imbalanced classes, raw accuracy is misleading, so evaluate using Precision, Recall, F1-score, and Precision-Recall AUC (PR-AUC). Use stratified train/test splits and cross-validation, apply class_weight="balanced" in models, tune decision thresholds to business costs, and if using oversampling like SMOTE, apply it strictly inside each training fold rather than before splitting.'),

-- 15. Statistics & Probability (5 questions for Data Scientist / AI-ML)
((SELECT id FROM topics WHERE slug = 'statistics-probability'), 'DATA_SCIENTIST', 'BEGINNER',
'Explain the difference between mean, median, and mode, and when median is preferred over mean.',
'mean arithmetic average|median middle value|mode most frequent|skewed distributions and outliers',
'The mean is the arithmetic average of values, the median is the middle value when sorted, and the mode is the most frequent value. The median is preferred over the mean for skewed distributions (like salaries or house prices) because extreme outliers heavily pull the mean while leaving the median stable.'),

((SELECT id FROM topics WHERE slug = 'statistics-probability'), 'DATA_SCIENTIST', 'BEGINNER',
'What is the Central Limit Theorem, and why is it foundational for statistics?',
'sampling distribution of sample mean|approaches normal distribution|large sample size n|enables confidence intervals and hypothesis tests',
'The Central Limit Theorem states that if you draw sufficiently large random samples from a population with finite variance, the sampling distribution of the sample mean approaches a normal distribution regardless of the original population''s shape. This justifies using normal-based confidence intervals and hypothesis tests in real-world data analysis.'),

((SELECT id FROM topics WHERE slug = 'statistics-probability'), 'DATA_SCIENTIST', 'INTERMEDIATE',
'Explain p-value and statistical significance in A/B testing, along with Type I and Type II errors.',
'null hypothesis|p-value probability under null|alpha threshold 0.05|Type I false positive|Type II false negative',
'In A/B testing, the p-value is the probability of observing a test statistic at least as extreme as the measured result assuming the null hypothesis (no difference) is true. If p < alpha (commonly 0.05), we reject the null hypothesis. A Type I error is a false positive (rejecting a true null), while a Type II error is a false negative (failing to detect a real effect).'),

((SELECT id FROM topics WHERE slug = 'statistics-probability'), 'AI_ML_ENGINEER', 'INTERMEDIATE',
'Explain the Bias-Variance Tradeoff in predictive modeling.',
'high bias underfitting|high variance overfitting|model complexity|total expected error',
'Bias is error caused by overly simplistic assumptions (underfitting), where the model misses true patterns in both train and test data. Variance is error from excessive sensitivity to training noise (overfitting), where training error is low but test error is high. Increasing model complexity reduces bias while increasing variance; good models balance both using cross-validation and regularization.'),

((SELECT id FROM topics WHERE slug = 'statistics-probability'), 'DATA_SCIENTIST', 'ADVANCED',
'Explain Bayes'' Theorem and how prior probability affects posterior conclusions in imbalanced tests.',
'P(A|B) = P(B|A)*P(A)/P(B)|prior likelihood evidence posterior|base rate fallacy in rare events',
'Bayes'' Theorem updates our belief about hypothesis A given observed evidence B: P(A|B) = P(B|A) * P(A) / P(B), combining the likelihood P(B|A) with the prior probability P(A). Ignoring a very low base rate (prior) leads to the base rate fallacy—for example, even a 99% accurate test for a rare condition occurring in 0.1% of cases yields mostly false positives among positive test results.'),

-- 16. Machine Learning & AI (5 questions for AI/ML Engineer & Data Scientist)
((SELECT id FROM topics WHERE slug = 'machine-learning-ai'), 'AI_ML_ENGINEER', 'BEGINNER',
'Explain the difference between supervised, unsupervised, and reinforcement learning.',
'labeled data vs unlabeled data|classification and regression|clustering and dimensionality reduction|reward signal and agent environment',
'Supervised learning trains on labeled input-output pairs for tasks like classification and regression. Unsupervised learning discovers hidden structure in unlabeled data through clustering (e.g., K-Means) or dimensionality reduction (e.g., PCA). Reinforcement learning trains an agent to make sequential decisions in an environment by maximizing cumulative rewards.'),

((SELECT id FROM topics WHERE slug = 'machine-learning-ai'), 'DATA_SCIENTIST', 'BEGINNER',
'Explain Precision, Recall, and F1-Score, and when to prioritize Recall over Precision.',
'Precision TP/(TP+FP)|Recall TP/(TP+FN)|F1 harmonic mean|high recall for medical diagnosis or fraud detection',
'Precision measures how many predicted positives are actually positive (TP / (TP + FP)), while Recall measures how many actual positives the model successfully caught (TP / (TP + FN)). F1-Score is their harmonic mean. Prioritize Recall when missing a positive case is costly, such as cancer screening or critical fraud detection.'),

((SELECT id FROM topics WHERE slug = 'machine-learning-ai'), 'AI_ML_ENGINEER', 'INTERMEDIATE',
'Compare L1 (Lasso) and L2 (Ridge) regularization and their effects on model weights.',
'penalty added to loss function|L1 absolute weights produces sparsity|L2 squared weights shrinks proportionally|prevents overfitting',
'Both L1 and L2 regularization add a penalty to the loss function to prevent overfitting. L1 (Lasso) penalizes the sum of absolute weights, driving less useful feature weights to exactly zero and performing automatic feature selection. L2 (Ridge) penalizes the sum of squared weights, shrinking all weights smoothly toward zero without eliminating correlated features completely.'),

((SELECT id FROM topics WHERE slug = 'machine-learning-ai'), 'AI_ML_ENGINEER', 'INTERMEDIATE',
'How do Gradient Boosting (e.g., XGBoost) and Random Forest differ as ensemble methods?',
'bagging parallel independent trees vs boosting sequential residual fitting|variance reduction vs bias reduction|learning rate and overfitting risk',
'Random Forest uses bagging: it trains many deep decision trees independently on bootstrap samples and averages their predictions, primarily reducing variance. Gradient Boosting builds shallow trees sequentially, where each new tree fits the residual errors of the combined previous trees, reducing bias. Boosting often achieves higher accuracy on tabular data but requires tuning learning rate and regularization to avoid overfitting.'),

((SELECT id FROM topics WHERE slug = 'machine-learning-ai'), 'AI_ML_ENGINEER', 'ADVANCED',
'Explain the Self-Attention mechanism in Transformers and how Retrieval-Augmented Generation (RAG) reduces LLM hallucinations.',
'Query Key Value scaled dot-product attention|parallel sequence context|RAG retrieves external verified documents|grounds prompt context without retraining',
'Self-Attention computes relationships between every token pair in a sequence using Query, Key, and Value projections via softmax(QK^T / sqrt(d_k))V, capturing long-range dependencies in parallel. Retrieval-Augmented Generation (RAG) embeds a user query, retrieves relevant verified documents from a vector/search store, and injects them into the LLM prompt so answers are grounded in up-to-date factual sources rather than parametric memory alone.');

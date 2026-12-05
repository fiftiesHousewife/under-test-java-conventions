# Common breaches, and their fixes

The rules code written with AI assistants breaks most often, with code that breaks each and code that doesn't. An
assistant writing code for a repo applying the plugin can read this before it starts.

## Declaration order

Static fields first, then instance fields, then constructors, then methods.

```java
// Breaks it: a field after a method
public class Basket {
    public int total() { return count * 2; }
    private int count;
}

// Passes
public class Basket {
    private int count;

    public int total() { return count * 2; }
}
```

## A fully qualified name where an import belongs

```java
// Breaks it
public java.util.List<String> names() { return java.util.List.of("a"); }

// Passes: imported, written by its simple name
import java.util.List;
public List<String> names() { return List.of("a"); }
```

A fully qualified name is right only where two types in the file share a simple name.

## Comments that only repeat the code or the name

```java
// Breaks it
/** A basket. */
public Basket() { }

/**
 * Adds an item.
 *
 * @param item the item
 */
public void add(final Item item) {
    // increment the count
    count++;
}

// Passes: say what the code can't, or say nothing. Javadoc is never required, and a @param tag is optional.
/**
 * Adds an item, counting it once however often it's added.
 *
 * @param item compared by its SKU, not by identity
 */
public void add(final Item item) {
    count++;
}
```

## Javadoc on code that isn't public

Javadoc goes only on a public type and its public members. Elsewhere, write a `//` comment, or nothing.

```java
// Breaks it
/** Parses one line. */
private Row parse(final String line) { ... }

// Passes
// One line of the export: fields separated by tabs, the last one optional.
private Row parse(final String line) { ... }
```

## A method too complex

Cyclomatic complexity of 5 at most, cognitive complexity of 6, boolean expressions of 3 operators. Split a method by
what it decides: each decision in a method of its own, named for it.

```java
// Breaks it: one method deciding everything
if (a && b || c && !d) { ... } else if (e) { ... } else if (f) { ... } else { ... }

// Passes: the condition named, each case its own method
if (isEligible(order)) { ship(order); } else { hold(order); }
```

## An exception rethrown without its cause

```java
// Breaks it: the stack trace that would explain the failure is lost
} catch (IOException e) {
    throw new IllegalStateException("can't read " + path);
}

// Passes
} catch (IOException e) {
    throw new UncheckedIOException("can't read " + path, e);
}
```

## A return value ignored

```java
// Breaks it: trim() changes nothing in place
name.trim();

// Passes
final String trimmed = name.trim();
```

## A public JUnit 5 test

```java
// Breaks it
public class BasketTest { @Test public void totals() { ... } }

// Passes
class BasketTest { @Test void totals() { ... } }
```

## More than one assertion in a test

One `assertThat` chain, one `verify`, or one `assertAll` grouping several checks.

```java
// Breaks it
assertThat(basket.count()).isEqualTo(2);
assertThat(basket.total()).isEqualTo(10);

// Passes
assertAll(
    () -> assertThat(basket.count()).isEqualTo(2),
    () -> assertThat(basket.total()).isEqualTo(10));
```

Every standard, with why: [the standards](standards.md).

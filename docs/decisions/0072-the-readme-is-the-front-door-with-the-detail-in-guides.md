---
status: accepted
decision-makers: Maintainers
group: Build
---

# The README is the front door, in a set order, with the detail in guides

## Context and Problem Statement

The README had grown into two long tables, every standard in a sentence of up to 480 characters and every setting, with paragraphs on what else the plugin does. A reader deciding whether to use the plugin, or how to start, had to read past all of it, and it showed no example of what the plugin reports. The standards' rows linked no record, so why each was what it is was a search away.

## Considered Options

* **A short README in a set order, with the detail in guides it links**
* **Keep everything in the README**: one page, but one a reader has to read all of
* **Shorten the README's tables only**: still no example of what it reports, and the settings' detail lost

## Decision Outcome

The README has, in order: the name, badges and one line saying what it does; what it does and for whom, in a few bullets; a quick start, as code; an example of what a build reports; a table of guides; its limits; the licence. It stays under about 100 lines, and says no version history or plans. The detail goes in guides in `docs/guides`, one task each: the standards (each with its decision record), the settings, what else the plugin sets up, moving to the plugin and marking a deliberate exception, common breaches, and running the checks in a sandbox.

### Consequences

* The table of standards that says the same as the records is [the standards guide](../guides/standards.md); the settings are in [the settings guide](../guides/settings.md). A new standard or setting adds its row there, with its record.
* A feature a repo can use has a line in a guide, and the guides' table in the README lists each guide.

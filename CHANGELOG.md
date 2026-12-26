# Changelog

## 0.1.0

Initial release.

- URLDNS gadget forge: offline generation of a `HashMap` holding one deferred-hash `URL`; deterministic `ac ed 00 05` streams.
- `forge` mode with `--gadget`, `--url`, `-o`, `--hex`, `-q`.
- `verify` mode: object graph walk with class list, values and hash codes; JDK-foreign classes flagged; `--json` output; non-resolving URL handler factory for safe inspection.
- `magic` mode: stream header and version check with non-zero exit on corruption.
- `list` mode: gadget registry.
- JUnit 5 suite covering stream round trips, forge determinism, pinned URLDNS resolve semantics, graph walking and flagging, hex dumps, JSON output and all CLI usage errors.
- Forged jar manifest carries `Add-Opens: java.base/java.net` for unattended `java -jar` usage.

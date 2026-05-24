# Prototypes

Small, self-contained code samples that illustrate system-design concepts.
Each topic is implemented in both Python and Java for side-by-side comparison.

## Directory layout

```
prototypes/
├── python/
│   └── <topic-name>/
│       └── <concept>.py
└── java/
    └── <topic-name>/
        └── <Concept>.java
```

- One folder per **topic** (e.g. `database-sharding`, `load-balancing`, `caching`).
- The same topic folder name is used under both `python/` and `java/`.
- Files inside a topic implement one specific **concept** each.

## Topics

| Topic | Python | Java |
|-------|--------|------|
| Database sharding | [python/database-sharding](python/database-sharding) | [java/database-sharding](java/database-sharding) |

## Running

Python:
```
python3 prototypes/python/database-sharding/range_based.py
```

Java:
```
cd prototypes/java/database-sharding
javac RangeBased.java && java RangeBased
```

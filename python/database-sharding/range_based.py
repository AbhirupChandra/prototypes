"""Range-based sharding prototype.

Each shard owns a contiguous range of keys (user_id).
Lookup is done by finding which range a key falls into.
"""


class RangeShardedDB:
    def __init__(self, ranges):
        # ranges: list of (start, end, shard_name)
        self.ranges = ranges
        self.shards = {name: {} for _, _, name in ranges}

    def _route(self, key):
        for start, end, name in self.ranges:
            if start <= key <= end:
                return name
        raise ValueError(f"No shard found for key {key}")

    def put(self, key, value):
        shard = self._route(key)
        self.shards[shard][key] = value
        return shard

    def get(self, key):
        shard = self._route(key)
        return self.shards[shard].get(key)

    def dump(self):
        for name, data in self.shards.items():
            print(f"  {name}: {data}")


if __name__ == "__main__":
    db = RangeShardedDB([
        (1, 1000, "shard_A"),
        (1001, 2000, "shard_B"),
        (2001, 3000, "shard_C"),
    ])

    users = {
        101: "Alice",
        1502: "Bob",
        2750: "Charlie",
        450: "Diana",
        1999: "Eve",
    }

    print("Inserting users into shards:")
    for uid, name in users.items():
        target = db.put(uid, name)
        print(f"  user_id={uid} ({name}) -> {target}")

    print("\nShard contents:")
    db.dump()

    print("\nLookup user_id=1502:", db.get(1502))

"""Hash-based sharding prototype.

Shard is chosen by hash(key) % num_shards.
Distributes keys uniformly; adding a shard reshuffles most data.
"""

import hashlib


class HashShardedDB:
    def __init__(self, num_shards):
        self.num_shards = num_shards
        self.shards = {i: {} for i in range(num_shards)}

    def _route(self, key):
        h = hashlib.md5(str(key).encode()).hexdigest()
        return int(h, 16) % self.num_shards

    def put(self, key, value):
        shard = self._route(key)
        self.shards[shard][key] = value
        return shard

    def get(self, key):
        shard = self._route(key)
        return self.shards[shard].get(key)

    def dump(self):
        for sid, data in self.shards.items():
            print(f"  shard_{sid}: {data}")


if __name__ == "__main__":
    db = HashShardedDB(num_shards=4)

    users = {
        "u101": "Alice",
        "u202": "Bob",
        "u303": "Charlie",
        "u404": "Diana",
        "u505": "Eve",
        "u606": "Frank",
        "u707": "Grace",
        "u808": "Henry",
    }

    print("Inserting users into shards:")
    for uid, name in users.items():
        target = db.put(uid, name)
        print(f"  {uid} ({name}) -> shard_{target}")

    print("\nShard contents:")
    db.dump()

    print("\nLookup u404:", db.get("u404"))

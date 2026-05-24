"""Static partitioning prototype.

Records are routed to a fixed shard based on a known attribute
(e.g. region, tenant_id). Mapping is configured up-front and
does not change without a manual migration.
"""


class StaticPartitionedDB:
    def __init__(self, partition_map):
        # partition_map: dict mapping attribute value -> shard name
        self.partition_map = partition_map
        self.shards = {name: {} for name in set(partition_map.values())}

    def _route(self, partition_key):
        if partition_key not in self.partition_map:
            raise ValueError(f"No shard configured for partition '{partition_key}'")
        return self.partition_map[partition_key]

    def put(self, partition_key, record_id, value):
        shard = self._route(partition_key)
        self.shards[shard][record_id] = value
        return shard

    def get(self, partition_key, record_id):
        shard = self._route(partition_key)
        return self.shards[shard].get(record_id)

    def dump(self):
        for name, data in self.shards.items():
            print(f"  {name}: {data}")


if __name__ == "__main__":
    db = StaticPartitionedDB({
        "IN": "shard_india",
        "US": "shard_us",
        "EU": "shard_eu",
        "UK": "shard_eu",
    })

    records = [
        ("IN", 1, "Aarav"),
        ("US", 2, "Bob"),
        ("EU", 3, "Cécile"),
        ("UK", 4, "Daniel"),
        ("IN", 5, "Esha"),
    ]

    print("Inserting records into shards:")
    for region, rid, name in records:
        target = db.put(region, rid, name)
        print(f"  region={region} id={rid} ({name}) -> {target}")

    print("\nShard contents:")
    db.dump()

    print("\nLookup IN/5:", db.get("IN", 5))

import java.util.*;

public class RangeBased {

    static class Range {
        int start, end;
        String shardName;
        Range(int start, int end, String shardName) {
            this.start = start;
            this.end = end;
            this.shardName = shardName;
        }
    }

    static class RangeShardedDB {
        private final List<Range> ranges;
        private final Map<String, Map<Integer, String>> shards = new LinkedHashMap<>();

        RangeShardedDB(List<Range> ranges) {
            this.ranges = ranges;
            for (Range r : ranges) shards.put(r.shardName, new LinkedHashMap<>());
        }

        private String route(int key) {
            for (Range r : ranges) {
                if (key >= r.start && key <= r.end) return r.shardName;
            }
            throw new IllegalArgumentException("No shard found for key " + key);
        }

        String put(int key, String value) {
            String shard = route(key);
            shards.get(shard).put(key, value);
            return shard;
        }

        String get(int key) {
            return shards.get(route(key)).get(key);
        }

        void dump() {
            shards.forEach((name, data) -> System.out.println("  " + name + ": " + data));
        }
    }

    public static void main(String[] args) {
        RangeShardedDB db = new RangeShardedDB(Arrays.asList(
                new Range(1, 1000, "shard_A"),
                new Range(1001, 2000, "shard_B"),
                new Range(2001, 3000, "shard_C")
        ));

        Map<Integer, String> users = new LinkedHashMap<>();
        users.put(101, "Alice");
        users.put(1502, "Bob");
        users.put(2750, "Charlie");
        users.put(450, "Diana");
        users.put(1999, "Eve");

        System.out.println("Inserting users into shards:");
        users.forEach((uid, name) -> {
            String target = db.put(uid, name);
            System.out.println("  user_id=" + uid + " (" + name + ") -> " + target);
        });

        System.out.println("\nShard contents:");
        db.dump();

        System.out.println("\nLookup user_id=1502: " + db.get(1502));
    }
}

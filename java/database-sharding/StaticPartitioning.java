import java.util.*;

public class StaticPartitioning {

    static class StaticPartitionedDB {
        private final Map<String, String> partitionMap;
        private final Map<String, Map<Integer, String>> shards = new LinkedHashMap<>();

        StaticPartitionedDB(Map<String, String> partitionMap) {
            this.partitionMap = partitionMap;
            for (String shardName : new LinkedHashSet<>(partitionMap.values())) {
                shards.put(shardName, new LinkedHashMap<>());
            }
        }

        private String route(String partitionKey) {
            if (!partitionMap.containsKey(partitionKey)) {
                throw new IllegalArgumentException("No shard configured for partition '" + partitionKey + "'");
            }
            return partitionMap.get(partitionKey);
        }

        String put(String partitionKey, int recordId, String value) {
            String shard = route(partitionKey);
            shards.get(shard).put(recordId, value);
            return shard;
        }

        String get(String partitionKey, int recordId) {
            return shards.get(route(partitionKey)).get(recordId);
        }

        void dump() {
            shards.forEach((name, data) -> System.out.println("  " + name + ": " + data));
        }
    }

    public static void main(String[] args) {
        Map<String, String> partitionMap = new LinkedHashMap<>();
        partitionMap.put("IN", "shard_india");
        partitionMap.put("US", "shard_us");
        partitionMap.put("EU", "shard_eu");
        partitionMap.put("UK", "shard_eu");

        StaticPartitionedDB db = new StaticPartitionedDB(partitionMap);

        Object[][] records = {
                {"IN", 1, "Aarav"},
                {"US", 2, "Bob"},
                {"EU", 3, "Cecile"},
                {"UK", 4, "Daniel"},
                {"IN", 5, "Esha"},
        };

        System.out.println("Inserting records into shards:");
        for (Object[] r : records) {
            String region = (String) r[0];
            int rid = (int) r[1];
            String name = (String) r[2];
            String target = db.put(region, rid, name);
            System.out.println("  region=" + region + " id=" + rid + " (" + name + ") -> " + target);
        }

        System.out.println("\nShard contents:");
        db.dump();

        System.out.println("\nLookup IN/5: " + db.get("IN", 5));
    }
}

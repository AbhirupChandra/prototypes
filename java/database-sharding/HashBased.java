import java.security.MessageDigest;
import java.math.BigInteger;
import java.util.*;

public class HashBased {

    static class HashShardedDB {
        private final int numShards;
        private final Map<Integer, Map<String, String>> shards = new LinkedHashMap<>();

        HashShardedDB(int numShards) {
            this.numShards = numShards;
            for (int i = 0; i < numShards; i++) shards.put(i, new LinkedHashMap<>());
        }

        private int route(String key) {
            try {
                MessageDigest md = MessageDigest.getInstance("MD5");
                byte[] digest = md.digest(key.getBytes());
                BigInteger n = new BigInteger(1, digest);
                return n.mod(BigInteger.valueOf(numShards)).intValue();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        int put(String key, String value) {
            int shard = route(key);
            shards.get(shard).put(key, value);
            return shard;
        }

        String get(String key) {
            return shards.get(route(key)).get(key);
        }

        void dump() {
            shards.forEach((sid, data) -> System.out.println("  shard_" + sid + ": " + data));
        }
    }

    public static void main(String[] args) {
        HashShardedDB db = new HashShardedDB(4);

        Map<String, String> users = new LinkedHashMap<>();
        users.put("u101", "Alice");
        users.put("u202", "Bob");
        users.put("u303", "Charlie");
        users.put("u404", "Diana");
        users.put("u505", "Eve");
        users.put("u606", "Frank");
        users.put("u707", "Grace");
        users.put("u808", "Henry");

        System.out.println("Inserting users into shards:");
        users.forEach((uid, name) -> {
            int target = db.put(uid, name);
            System.out.println("  " + uid + " (" + name + ") -> shard_" + target);
        });

        System.out.println("\nShard contents:");
        db.dump();

        System.out.println("\nLookup u404: " + db.get("u404"));
    }
}

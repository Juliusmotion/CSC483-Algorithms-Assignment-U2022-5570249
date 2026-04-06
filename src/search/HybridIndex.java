// Q1C: hybrid search structure
// ============================================================
package search;

import java.util.ArrayList;
import java.util.HashMap;

// Hybrid index: ArrayList sorted by id (binary search) + HashMap keyed by name (O(1) lookup)
public class HybridIndex {

    private final ArrayList<Product> byId   = new ArrayList<>();
    private final HashMap<String,Product> byName = new HashMap<>();

    // load from pre-sorted array - O(n) since no shifting needed
    public void bulkLoad(Product[] sorted) {
        for (Product p : sorted) {
            byId.add(p);
            byName.put(p.getProductName(), p);
        }
    }

    // insert one product - O(log n) find position + O(n) shift = O(n) overall
    public void addProduct(Product p) {
        byId.add(insertPos(p.getProductId()), p);
        byName.put(p.getProductName(), p);
    }

    // binary search for insertion index
    private int insertPos(int id) {
        int lo = 0, hi = byId.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            if (byId.get(mid).getProductId() < id) lo = mid + 1;
            else hi = mid - 1;
        }
        return lo;
    }

    // O(1) average name lookup
    public Product searchByName(String name) { return byName.get(name); }

    // O(log n) id lookup
    public Product searchById(int id) {
        int lo = 0, hi = byId.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            Product p = byId.get(mid);
            if (p.getProductId() == id) return p;
            else if (p.getProductId() < id)  lo = mid + 1;
            else hi = mid - 1;
        }
        return null;
    }

    public int size() { return byId.size(); }
}

// Q1B.2 and Q1B.3
// ============================================================
package search;

// Static search methods + addProduct for Q1
public class SearchAlgorithms {

    // sequential search by id - O(n) worst case, works on unsorted arrays
    public static Product sequentialSearchById(Product[] arr, int targetId) {
        for (Product p : arr) {
            if (p.getProductId() == targetId) return p;
        }
        return null;
    }

    // binary search by id - O(log n), array must be sorted by productId
    public static Product binarySearchById(Product[] arr, int targetId) {
        int lo = 0, hi = arr.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            int mid_id = arr[mid].getProductId();
            if (mid_id == targetId) return arr[mid];
            else if (mid_id < targetId) lo = mid + 1;
            else hi = mid - 1;
        }
        return null;
    }

    // name search - has to be sequential since names are unsorted, case-insensitive
    public static Product searchByName(Product[] arr, String name) {
        for (Product p : arr) {
            if (p.getProductName().equalsIgnoreCase(name)) return p;
        }
        return null;
    }

    // insert into sorted array while keeping it sorted - returns new array of length n+1
    // O(n) because shifting elements after the insert point takes linear time
    public static Product[] addProduct(Product[] arr, Product newProd) {
        Product[] result = new Product[arr.length + 1];
        int pos = 0;

        while (pos < arr.length && arr[pos].getProductId() < newProd.getProductId()) {
            result[pos] = arr[pos];
            pos++;
        }

        result[pos] = newProd;

        for (int i = pos; i < arr.length; i++) result[i + 1] = arr[i];

        return result;
    }
}
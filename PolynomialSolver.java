import java.io.FileReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;
import org.json.JSONObject;
import org.json.JSONTokener;

public class PolynomialSolver {

    public static void main(String[] args) {
        try {
            // Read the JSON file
            JSONObject jsonObject = new JSONObject(new JSONTokener(new FileReader("input.json")));
            JSONObject keys = jsonObject.getJSONObject("keys");
            int k = keys.getInt("k"); // number of roots needed

            // Prepare to collect numeric keys in order
            TreeSet<Integer> sortedKeys = new TreeSet<>();
            Iterator<String> it = jsonObject.keys();
            while (it.hasNext()) {
                String key = it.next();
                if (!key.equals("keys")) {
                    sortedKeys.add(Integer.parseInt(key));
                }
            }

            // Read roots in numeric order
            List<BigDecimal> roots = new ArrayList<>();
            for (int key : sortedKeys) {
                if (roots.size() >= k) break;

                JSONObject rootObj = jsonObject.getJSONObject(String.valueOf(key));
                int base = Integer.parseInt(rootObj.getString("base"));
                String valueStr = rootObj.getString("value");

                BigDecimal root = new BigDecimal(new BigInteger(valueStr, base));
                roots.add(root);
            }

            // Print roots for verification
            System.out.println("Roots used for polynomial:");
            for (BigDecimal r : roots) {
                System.out.println(r.toPlainString());
            }

            // Compute constant term: c = (-1)^degree * product of roots
            BigDecimal constant = BigDecimal.ONE;
            for (BigDecimal r : roots) {
                constant = constant.multiply(r);
            }

            // If degree (k-1) is odd, negate the product
            if ((k - 1) % 2 == 1) {
                constant = constant.negate();
            }

            System.out.println("\nThe constant term c is:");
            System.out.println(constant.toPlainString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

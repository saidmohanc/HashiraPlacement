import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;
import org.json.JSONException;

public class PolynomialSolver {

    public static void main(String[] args) {
        try {
            // Path to the input JSON file
            String filePath = "input.json"; // Make sure this file is in the same folder

            // Read the file content into a string
            String content = new String(Files.readAllBytes(Paths.get(filePath)));

            // Parse the JSON content
            JSONObject json = new JSONObject(content);

            // Read 'keys' object
            JSONObject keys = json.getJSONObject("keys");
            int n = keys.getInt("n");
            int k = keys.getInt("k");

            // Lists to store x and y values
            List<BigInteger> xList = new ArrayList<>();
            List<BigInteger> yList = new ArrayList<>();

            int count = 0;
            for (int i = 1; count < k && i <= n + 10; i++) {
                String index = String.valueOf(i);
                if (json.has(index)) {
                    JSONObject root = json.getJSONObject(index);
                    int base = Integer.parseInt(root.getString("base"));
                    String value = root.getString("value");
                    BigInteger y = new BigInteger(value, base);
                    xList.add(BigInteger.valueOf(i));
                    yList.add(y);
                    count++;
                }
            }

            if (count < k) {
                System.out.println("Not enough roots to solve the polynomial.");
                return;
            }

            // Create augmented matrix for Gaussian elimination
            int m = k - 1; // degree of polynomial
            double[][] mat = new double[k][k + 1];

            for (int row = 0; row < k; row++) {
                BigInteger x = xList.get(row);
                BigInteger y = yList.get(row);

                for (int col = 0; col < k; col++) {
                    mat[row][col] = Math.pow(x.doubleValue(), m - col);
                }
                mat[row][k] = y.doubleValue();
            }

            // Solve the matrix using Gaussian elimination
            double[] solution = gaussianElimination(mat, k);

            // Print only the constant term (last coefficient)
            System.out.println("The constant term c is: " + solution[k - 1]);

        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        } catch (JSONException e) {
            System.out.println("JSON error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static double[] gaussianElimination(double[][] mat, int n) {
        for (int i = 0; i < n; i++) {
            int maxRow = i;
            for (int k = i + 1; k < n; k++) {
                if (Math.abs(mat[k][i]) > Math.abs(mat[maxRow][i])) {
                    maxRow = k;
                }
            }
            double[] temp = mat[i];
            mat[i] = mat[maxRow];
            mat[maxRow] = temp;

            for (int k = i + 1; k < n; k++) {
                double factor = mat[k][i] / mat[i][i];
                for (int j = i; j <= n; j++) {
                    mat[k][j] -= factor * mat[i][j];
                }
            }
        }

        double[] solution = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            solution[i] = mat[i][n];
            for (int j = i + 1; j < n; j++) {
                solution[i] -= mat[i][j] * solution[j];
            }
            solution[i] /= mat[i][i];
        }
        return solution;
    }
}

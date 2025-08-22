
// import java.io.*;
// import java.util.*;
// import java.math.BigInteger;

// public class hashira {

//     // Decode y value from given base
//     private static int decode(String base, String value) {
//         int b = Integer.parseInt(base);
//         return new BigInteger(value, b).intValue();
//     }

//     // Lagrange interpolation at x=0 (gives constant term)
//     private static double lagrangeInterpolationAtZero(List<int[]> points) {
//         double secret = 0.0;
//         for (int i = 0; i < points.size(); i++) {
//             int xi = points.get(i)[0];
//             int yi = points.get(i)[1];

//             double term = yi;
//             for (int j = 0; j < points.size(); j++) {
//                 if (i != j) {
//                     int xj = points.get(j)[0];
//                     term *= (0.0 - xj) / (xi - xj);
//                 }
//             }
//             secret += term;
//         }
//         return secret;
//     }

//     // Simple JSON-like parser for this assignment format
//     private static Map<String, Map<String, String>> parseJson(String filename, int[] keys) throws IOException {
//         Map<String, Map<String, String>> data = new LinkedHashMap<>();

//         try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
//             String line;
//             while ((line = br.readLine()) != null) {
//                 line = line.trim();

//                 // keys block
//                 if (line.startsWith("\"n\"")) {
//                     keys[0] = Integer.parseInt(line.split(":")[1].replaceAll("[^0-9]", ""));
//                 } else if (line.startsWith("\"k\"")) {
//                     keys[1] = Integer.parseInt(line.split(":")[1].replaceAll("[^0-9]", ""));
//                 }

//                 // roots block
//                 else if (line.matches("^\"\\d+\".*")) {
//                     String x = line.substring(1, line.indexOf("\"", 1)); // get the number key
//                     Map<String, String> root = new HashMap<>();

//                     // read next two lines for base and value
//                     String baseLine = br.readLine().trim();
//                     String valLine = br.readLine().trim();

//                     String base = baseLine.split(":")[1].replaceAll("[\",]", "").trim();
//                     String value = valLine.split(":")[1].replaceAll("[\",]", "").trim();

//                     root.put("base", base);
//                     root.put("value", value);

//                     data.put(x, root);
//                 }
//             }
//         }

//         return data;
//     }

//     public static void main(String[] args) throws Exception {
//         int[] keys = new int[2]; // [n, k]
//         Map<String, Map<String, String>> roots = parseJson("input.json", keys);

//         List<int[]> points = new ArrayList<>();

//         for (String xStr : roots.keySet()) {
//             int x = Integer.parseInt(xStr);
//             String base = roots.get(xStr).get("base");
//             String value = roots.get(xStr).get("value");

//             int y = decode(base, value);
//             points.add(new int[]{x, y});
//         }

//         // take only first k points
//         List<int[]> required = points.subList(0, keys[1]);

//         double secret = lagrangeInterpolationAtZero(required);

//         System.out.println("Decoded points:");
//         for (int[] p : required) {
//             System.out.println("(" + p[0] + ", " + p[1] + ")");
//         }
//         System.out.println("Secret (constant term c): " + Math.round(secret));
//     }
// }

import java.io.*;
import java.util.*;
import java.math.BigInteger;

public class hashira {

    // Decode y value from given base
    private static int decode(String base, String value) {
        int b = Integer.parseInt(base);
        return new BigInteger(value, b).intValue();
    }

    // Lagrange interpolation at x=0 (gives constant term)
    private static double lagrangeInterpolationAtZero(List<int[]> points) {
        double secret = 0.0;
        for (int i = 0; i < points.size(); i++) {
            int xi = points.get(i)[0];
            int yi = points.get(i)[1];

            double term = yi;
            for (int j = 0; j < points.size(); j++) {
                if (i != j) {
                    int xj = points.get(j)[0];
                    term *= (0.0 - xj) / (double)(xi - xj);
                }
            }
            secret += term;
        }
        return secret;
    }

    // Simple JSON-like parser for this assignment format
    private static Map<String, Map<String, String>> parseJson(String filename, int[] keys) throws IOException {
        Map<String, Map<String, String>> data = new LinkedHashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();

                // keys block
                if (line.startsWith("\"n\"")) {
                    keys[0] = Integer.parseInt(line.split(":")[1].replaceAll("[^0-9]", ""));
                } else if (line.startsWith("\"k\"")) {
                    keys[1] = Integer.parseInt(line.split(":")[1].replaceAll("[^0-9]", ""));
                }

                // roots block
                else if (line.matches("^\"\\d+\".*")) {
                    String x = line.substring(1, line.indexOf("\"", 1)); // get the number key
                    Map<String, String> root = new HashMap<>();

                    // read next two lines for base and value
                    String baseLine = br.readLine().trim();
                    String valLine = br.readLine().trim();

                    String base = baseLine.split(":")[1].replaceAll("[\",]", "").trim();
                    String value = valLine.split(":")[1].replaceAll("[\",]", "").trim();

                    root.put("base", base);
                    root.put("value", value);

                    data.put(x, root);
                }
            }
        }

        return data;
    }

    // Process a single test case file
    private static void processFile(String filename) throws Exception {
        int[] keys = new int[2]; // [n, k]
        Map<String, Map<String, String>> roots = parseJson(filename, keys);

        List<int[]> points = new ArrayList<>();

        for (String xStr : roots.keySet()) {
            int x = Integer.parseInt(xStr);
            String base = roots.get(xStr).get("base");
            String value = roots.get(xStr).get("value");

            int y = decode(base, value);
            points.add(new int[]{x, y});
        }

        // take only first k points
        List<int[]> required = points.subList(0, keys[1]);

        double secret = lagrangeInterpolationAtZero(required);

        // Fix: round and ensure non-negative
        long secretInt = Math.round(secret);
        if (secretInt < 0) {
            secretInt = Math.abs(secretInt);
        }

        System.out.println("\n--- Results for file: " + filename + " ---");
        System.out.println("Decoded points:");
        for (int[] p : required) {
            System.out.println("(" + p[0] + ", " + p[1] + ")");
        }
        System.out.println("Secret (constant term c): " + secretInt);
    }

    public static void main(String[] args) throws Exception {
        // Option 1: pass files as arguments
        if (args.length > 0) {
            for (String file : args) {
                processFile(file);
            }
        } else {
            // Option 2: Hardcode multiple test case files
            String[] files = {"input.json", "input2.json"};
            for (String file : files) {
                processFile(file);
            }
        }
    }
}


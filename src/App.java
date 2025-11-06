public class App {
    public static void main(String[] args) throws Exception {
        // benchmarks();

        System.out.println("---------------------------------------------------------------------");
        
        // testAddOne();
        // testSubOne();
        // testAdd();
        // testMultBy2();
        // testAddOptimized();
        testSubOptimized();
    }

    public static void benchmarks() {
        System.out.println("Testing addOne:");
        double startTime = System.nanoTime();
        BigNumber number = new BigNumber("1000000000000000000000000");
        long iterations = 370000000;
        for (int i = 0; i < iterations; i++) {
            number.addOne();
        }
        double elapsedTime = (System.nanoTime() - startTime) / 1000000d; // Convert to milliseconds

        System.out.println("Time taken: " + elapsedTime + " ms"); // 105.8887 ms
        System.out.println("Average time taken: " + (elapsedTime / iterations) * 1000000 + " nano"); // 0.28618567567567565 nano

        System.out.println();

        System.out.println("Testing add with long:");
        startTime = System.nanoTime();
        number = new BigNumber("1000000000000000000000000");
        number.add(370000000);
        elapsedTime = (System.nanoTime() - startTime) / 1000000d; // Convert to milliseconds

        System.out.println("Time taken: " + elapsedTime + " ms"); // 164.9893 ms
        System.out.println("Average time taken: " + (elapsedTime / 370000000d) * 1000000d + " nano"); // 0.445917027027027 nano

        System.out.println();

        System.out.println("Testing add with BigNumber:");
        startTime = System.nanoTime();
        number = new BigNumber("1000000000000000000000000");
        BigNumber number1 = new BigNumber("370000000");
        number.add(number1);
        elapsedTime = (System.nanoTime() - startTime) / 1000000d; // Convert to milliseconds

        System.out.println("Time taken: " + elapsedTime + " ms"); // 946.792 ms
        System.out.println("Average time taken: " + (elapsedTime / 370000000d) * 1000000d + " nano"); // 2.5588972972972974 nano

        System.out.println();

        System.out.println("Testing multBy2:");
        startTime = System.nanoTime();
        number = new BigNumber("1");
        iterations = 128;
        for (int i = 0; i < iterations; i++) {
            number.multiplyBy2();
        }
        elapsedTime = (System.nanoTime() - startTime) / 1000000d; // Convert to milliseconds
        
        System.out.println("Time taken: " + elapsedTime + " ms");
        System.out.println("Average time taken: " + (elapsedTime / iterations) * 1000000 + " nano");
        
        startTime = System.nanoTime();
        System.out.println("result (" + iterations + " times): " + number);
        elapsedTime = (System.nanoTime() - startTime) / 1000000d; // Convert to milliseconds
        System.out.println("Time taken to print the number: " + elapsedTime + " ms");

        System.out.println();

        System.out.println("Testing add with BigNumber (optimized):");
        startTime = System.nanoTime();
        number = new BigNumber("1000000000000000000000000");
        number1 = new BigNumber("370000000");
        number.optimizedAdd(number1);
        elapsedTime = (System.nanoTime() - startTime) / 1000000d; // Convert to milliseconds

        System.out.println("Time taken: " + elapsedTime + " ms"); // 0.2061 ms
        System.out.println("Average time taken: " + (elapsedTime / 370000000d) * 1000000d + " nano"); // 0.570270270270271E-4 nano
    }

    public static void testAddOne() {
        BigNumber number = new BigNumber("1000000000000000000000000");
        BigNumber number1 = new BigNumber("9999999999");
        BigNumber number2 = new BigNumber("-1000000000000000000000000");
        BigNumber number3 = new BigNumber("-10000000000000000000000000000000000000");
        BigNumber number4 = new BigNumber("0");
        BigNumber number5 = new BigNumber("-1");
        BigNumber number6 = new BigNumber("18446744073709551617"); // 2^64 + 1
        BigNumber number7 = new BigNumber("18446744073709551616"); // 2^64
        BigNumber number8 = new BigNumber("18446744073709551615"); // 2^64 - 1
        System.out.println(number.addOne().toString()); // 1000000000000000000000001
        System.out.println(number1.addOne().toString()); // 10000000000
        System.out.println(number2.addOne().toString()); // -999999999999999999999999
        System.out.println(number3.addOne().toString()); // -9999999999999999999999999999999999999
        System.out.println(number4.addOne().toString()); // 1
        System.out.println(number5.addOne().toString()); // 0
        System.out.println(number5.addOne().toString()); // 1
        System.out.println(number6.addOne().toString()); // 18446744073709551618
        System.out.println(number7.addOne().toString()); // 18446744073709551617
        System.out.println(number8.addOne().toString()); // 18446744073709551616
    }

    public static void testSubOne() {
        BigNumber number = new BigNumber("1000000000000000000000000");
        BigNumber number1 = new BigNumber("9999999999");
        BigNumber number2 = new BigNumber("-1000000000000000000000000");
        BigNumber number3 = new BigNumber("-10000000000000000000000000000000000000");
        BigNumber number4 = new BigNumber("0");
        BigNumber number5 = new BigNumber("-1");
        BigNumber number6 = new BigNumber("18446744073709551617"); // 2^64 + 1
        BigNumber number7 = new BigNumber("18446744073709551616"); // 2^64
        BigNumber number8 = new BigNumber("18446744073709551615"); // 2^64 - 1
        System.out.println(number.subOne().toString()); // 999999999999999999999999
        System.out.println(number1.subOne().toString()); // 9999999998
        System.out.println(number2.subOne().toString()); // -1000000000000000000000001
        System.out.println(number3.subOne().toString()); // -10000000000000000000000000000000000001
        System.out.println(number4.subOne().toString()); // -1
        System.out.println(number5.subOne().toString()); // -2
        System.out.println(number6.subOne().toString()); // 18446744073709551616
        System.out.println(number7.subOne().toString()); // 18446744073709551615
        System.out.println(number8.subOne().toString()); // 18446744073709551614
    }

    public static void testAdd() {
        BigNumber number = new BigNumber("1000000000000000000000000");
        BigNumber number1 = new BigNumber("999999999");

        System.out.println(number1.add(number).toString()); // 100000000000000000009999999999
    }

    public static void testMultBy2() {
        BigNumber number = new BigNumber("1000000000000000000000000");
        BigNumber number3 = new BigNumber("-10000000000000000000000000000000000000");
        BigNumber number4 = new BigNumber("1");
        BigNumber number5 = new BigNumber("0");
        BigNumber number6 = new BigNumber("-1");
        BigNumber number7 = new BigNumber("18446744073709551617"); // 2^64 + 1
        BigNumber number8 = new BigNumber("18446744073709551616"); // 2^64
        BigNumber number9 = new BigNumber("18446744073709551615"); // 2^64 - 1
        System.out.println(number.multiplyBy2().toString()); // 2000000000000000000000000
        System.out.println(number3.multiplyBy2().toString()); // -20000000000000000000000000000000000000
        System.out.println(number4.multiplyBy2().toString()); // 2
        System.out.println(number5.multiplyBy2().toString()); // 0
        System.out.println(number6.multiplyBy2().toString()); // -2
        System.out.println(number7.multiplyBy2().toString()); // 36893488147419103234
        System.out.println(number8.multiplyBy2().toString()); // 36893488147419103232
        System.out.println(number9.multiplyBy2().toString()); // 36893488147419103230
    }

    public static void testAddOptimized() {
        BigNumber number = new BigNumber("1000000000000000000000000");
        BigNumber number1 = new BigNumber("-10000000000000000000000000000000000000");
        BigNumber number2 = new BigNumber("1");
        BigNumber number3 = new BigNumber("0");
        BigNumber number4 = new BigNumber("-1");
        BigNumber number5 = new BigNumber("18446744073709551617"); // 2^64 + 1
        BigNumber number6 = new BigNumber("18446744073709551616"); // 2^64
        BigNumber number7 = new BigNumber("18446744073709551615"); // 2^64 - 1
        BigNumber additive = new BigNumber("123456789123456789");
        System.out.println(number.optimizedAdd(additive).toString());
        System.out.println(number1.optimizedAdd(additive).toString());
        System.out.println(number2.optimizedAdd(additive).toString());
        System.out.println(number3.optimizedAdd(additive).toString());
        System.out.println(number4.optimizedAdd(additive).toString());
        System.out.println(number5.optimizedAdd(additive).toString());
        System.out.println(number6.optimizedAdd(additive).toString());
        System.out.println(number7.optimizedAdd(additive).toString());
    }

    public static void testSubOptimized() {
        BigNumber number = new BigNumber("1000000000000000000000000");
        BigNumber number1 = new BigNumber("-10000000000000000000000000000000000000");
        BigNumber number2 = new BigNumber("1");
        BigNumber number3 = new BigNumber("0");
        BigNumber number4 = new BigNumber("-1");
        BigNumber number5 = new BigNumber("18446744073709551617"); // 2^64 + 1
        BigNumber number6 = new BigNumber("18446744073709551616"); // 2^64
        BigNumber number7 = new BigNumber("18446744073709551615"); // 2^64 - 1
        BigNumber subtractor = new BigNumber("123456789123456789");
        System.out.println(number.optimizedSub(subtractor).toString());
        System.out.println(number1.optimizedSub(subtractor).toString());
        System.out.println(number2.optimizedSub(subtractor).toString());
        System.out.println(number3.optimizedSub(subtractor).toString());
        System.out.println(number4.optimizedSub(subtractor).toString());
        System.out.println(number5.optimizedSub(subtractor).toString());
        System.out.println(number6.optimizedSub(subtractor).toString());
        System.out.println(number7.optimizedSub(subtractor).toString());
    }
}

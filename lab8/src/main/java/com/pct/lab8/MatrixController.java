package com.pct.lab8;

import org.springframework.web.bind.annotation.*;
import java.util.Arrays;
import java.util.stream.IntStream;

@RestController
@CrossOrigin(origins = "*") //момент пов'язаний з доступом до серверу
@RequestMapping("/api")
public class MatrixController {

    @GetMapping("/server-multiply")
    public String serverMultiply(@RequestParam int n) {
        long startGen = System.currentTimeMillis();
        double[][] a = new double[n][n];
        double[][] b = new double[n][n];

        for (int i = 0; i < n; i++) {
            Arrays.fill(a[i], 1.5);
            Arrays.fill(b[i], 2.0);
        }
        long startCalc = System.currentTimeMillis();

        double[][] c = multiplyParallel(a, b, n);

        long endCalc = System.currentTimeMillis();

        return String.format(
                "Варіант 1 (Дані на сервері): Розмір %dx%d. Час генерації: %d мс. Час множення: %d мс.",
                n, n, (startCalc - startGen), (endCalc - startCalc)
        );
    }

    @PostMapping("/client-multiply")
    public String clientMultiply(@RequestBody MatrixRequest request) {
        long startReceive = System.currentTimeMillis();

        double[][] a = request.getA();
        double[][] b = request.getB();
        int n = a.length;

        long startCalc = System.currentTimeMillis();

        double[][] c = multiplyParallel(a, b, n);

        long endCalc = System.currentTimeMillis();

        return String.format(
                "Варіант 2 (Дані від клієнта): Розмір %dx%d. Час прийому/розпакування: %d мс. Час множення: %d мс.",
                n, n, (startCalc - startReceive), (endCalc - startCalc)
        );
    }

    private double[][] multiplyParallel(double[][] a, double[][] b, int n) {
        double[][] c = new double[n][n];

        //Метод нижче автоматично розкидає цикли по всіх ядрах процесора
        IntStream.range(0, n).parallel().forEach(i -> {
            for (int j = 0; j < n; j++) {
                double sum = 0;
                for (int k = 0; k < n; k++) {
                    sum += a[i][k] * b[k][j];
                }
                c[i][j] = sum;
            }
        });
        return c;
    }

    //Оскільки я працюю з даними від клієнта, вочевидь, їх треба якось отримати. Ось це допоміжний метод для отримання даних через JSON
    public static class MatrixRequest {
        private double[][] a;
        private double[][] b;

        public double[][] getA() { return a; }
        public void setA(double[][] a) { this.a = a; }
        public double[][] getB() { return b; }
        public void setB(double[][] b) { this.b = b; }
    }
}
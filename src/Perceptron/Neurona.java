/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Perceptron;

import java.util.*;

public class Neurona {
    String[] X;                 
    String[] W;                
    char[] array_nombre;        
    String NET;                 
    private String objetivo;   

    private final Set<String> paresCV = new HashSet<>();           
    private final Map<String, Integer> freqCV = new HashMap<>();   
    private final Random rnd = new Random();

    public Neurona(String[] X, String[] W) {
        this.X = X;
        this.W = W;
        this.NET = "";
        this.array_nombre = new char[50];
        inicializarParesCV();
    }

    private void inicializarParesCV() {
        for (String c : X) {
            for (String v : W) {
                String par = c + v;
                paresCV.add(par);
                freqCV.put(par, 1);
            }
        }
    }

    private static boolean esVocal(char c) {
        return "aeiouáéíóú".indexOf(Character.toLowerCase(c)) >= 0;
    }
    
    private static boolean esConsonante(char c) {
        char l = Character.toLowerCase(c);
        return l >= 'a' && l <= 'z' && !esVocal(l);
    }
    
    private static String limpiar(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    public void entrenamiento(String nombre) {
        this.NET = "";
        this.objetivo = limpiar(nombre);

        for (String par : paresCV) {
            freqCV.put(par, 1);
        }

        String limpio = limpiar(nombre);
        Arrays.fill(this.array_nombre, '\0');
        for (int i = 0; i < Math.min(limpio.length(), this.array_nombre.length); i++) {
            this.array_nombre[i] = limpio.charAt(i);
        }

        char[] ch = limpio.toCharArray();
        for (int i = 0; i < ch.length - 1; i++) {
            if (esConsonante(ch[i]) && esVocal(ch[i + 1])) {
                String par = "" + ch[i] + ch[i + 1];
                if (paresCV.contains(par)) {
                    freqCV.put(par, freqCV.getOrDefault(par, 1) + 15);
                }
            }
        }
    }


    private String elegirParCV() {
        List<String> paresList = new ArrayList<>(paresCV);
        int total = 0;
        for (String p : paresList) {
            total += freqCV.getOrDefault(p, 1);
        }
        
        if (total == 0) {
            int idx = rnd.nextInt(paresList.size());
            return paresList.get(idx);
        }
        
        int tiro = rnd.nextInt(total);
        int acum = 0;
        for (String p : paresList) {
            acum += freqCV.getOrDefault(p, 1);
            if (tiro < acum) {
                return p;
            }

        int idx = rnd.nextInt(paresCV.size());
        return new ArrayList<>(paresCV).get(idx);
        }
        
        return paresList.get(rnd.nextInt(paresList.size()));
    }

    private String generarPalabra(int silabas) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < silabas; i++) {
            sb.append(elegirParCV());
        }
        return sb.toString();
    }

    public String getObjetivo() {
        return objetivo;
    }
    
    public String getNET() {
        return NET;
    }
    
    public int alimentar(int cantidad, int minSil, int maxSil, int contadorInicial) {
        StringBuilder log = new StringBuilder();
        int encontrado = 0;
        int contador = contadorInicial;

        log.append("=== GENERANDO ").append(cantidad).append(" PALABRAS ===\n");
        log.append("Objetivo: '").append(objetivo).append("'\n");
        log.append("Configuración: ").append(cantidad).append(" palabras, ")
           .append(minSil).append("-").append(maxSil).append(" silabas\n\n");

        for (int i = 0; i < cantidad; i++) {
            int silabas = minSil + rnd.nextInt(Math.max(1, (maxSil - minSil + 1)));
            String palabra = generarPalabra(silabas);

            boolean esObjetivo = palabra.equals(objetivo);
            if (esObjetivo) encontrado = 1;

            log.append(String.format("%3d: %-12s", contador, palabra));
            if (esObjetivo) {
                log.append(" *** ENCONTRADO ***");
            }
            log.append("\n");

            contador++;
        }

        this.NET = log.toString();
        return encontrado;
    }


}

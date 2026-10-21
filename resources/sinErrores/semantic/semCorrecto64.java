///[SinErrores]
// Arreglos: base primitiva, referencia, parametro de tipo y tipo parametrizado, en atributos,
// retornos, parametros formales y constructores

class Alfa {
}

class Caja<T> {
}

class Tablas {
    int[] uno;
    int[][] dos;
    boolean[] flags;
    char[] letras;
    float[] reales;
    double[] dobles;
    Alfa[] objetos;
    Alfa[][][] cubo;
    String[] textos;
    Caja<Alfa>[] mixtos;

    Tablas() { }

    int[] devolver(int[] entrada, Alfa[] salida) { return null; }

    Caja<String>[][] matriz(Caja<String>[] origen) { return null; }
}

class Generica<T> {
    T[] datos;
    T[][] matriz;
    T[] conTamano(int n) { return null; }
    Generica(T[] inicial) { }
}

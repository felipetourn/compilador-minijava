///[SinErrores]
// Los miembros privados no se heredan

class Padre {
    private int x;
    private int calcular() { return 0; }
    private void mostrar() { }
}

class Hijo extends Padre {
    boolean x;
    char calcular() { return 'a'; }
    static void mostrar() { }
}

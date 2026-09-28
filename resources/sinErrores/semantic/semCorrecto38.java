///[SinErrores]
// Los miembros privados no se heredan

class Padre {
    private int x;
    private int calcular() { }
    private void mostrar() { }
}

class Hijo extends Padre {
    boolean x;
    char calcular() { }
    static void mostrar() { }
}

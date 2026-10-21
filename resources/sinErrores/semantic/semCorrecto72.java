///[SinErrores]
// Los miembros privados conviven con un contrato: no cumplen el contrato, no chocan con el
// metodo que si lo cumple y no se heredan. Solo se rechaza el private que ocupa la clave pedida

interface Iota {
    void m();
}

class Alfa implements Iota {
    public void m() { }
    private void m(int extra) { }

    private void ayuda() { }
    private int contador;
    private Alfa() { }

    private static <T> T identidad(T t) { return null; }
}

class Hija extends Alfa {
    void ayuda() { }
    int contador() { return 0; }
    void m(String texto) { }
}

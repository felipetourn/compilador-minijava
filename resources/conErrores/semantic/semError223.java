///[Error:m|10]
// La aridad sigue mandando: alcanza con que exista un metodo con la clave pedida

interface Iota {
    void m();
    void n();
}

class Alfa implements Iota {
    private void m() { }
    public void n() { }
    public void m(int extra) { }
}

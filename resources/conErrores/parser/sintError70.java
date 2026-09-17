///[Error:public|4]
// Interfaces: visibilidad, cuerpo de metodo, atributos y static
interface Inter1 {
    public void m();
}

interface Inter2 {
    void m() { }
}

interface Inter3 {
    int campo;
}

interface Inter4 {
    static void m();
}

interface Inter5 {
    void m()
}

interface Inter6 {
    Inter6() ;
}

interface Inter7 implements Otra {
    int m();
}

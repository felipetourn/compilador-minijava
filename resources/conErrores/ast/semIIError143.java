///[Error:=|6]
// Actualizacion del for que es una asignacion con tipo incompatible - ln: 6
class A1 {
    void m1()
    {
        for (int i = 0; i < 3; i = true) { }
    }

    void m2() { }
}

class Init{
    static void main()
    { }
}

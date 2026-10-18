///[Error:next|11]
// El metodo next de una clase que implementa MiniIterable<String> tiene que retornar String - ln: 11
class Lista implements MiniIterable<String> {
    void start() { }

    boolean hasNext()
    {
        return false;
    }

    int next()
    {
        return 0;
    }
}

class Init{
    static void main()
    { }
}

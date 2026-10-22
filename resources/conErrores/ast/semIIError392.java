///[Error:}|9]
// Falta el return: un foreach no garantiza que el cuerpo del metodo retorne - ln: 9
class A1 {
    int m1(MiniIterable<String> xs)
    {
        for (String s : xs) {
            return 1;
        }
    }
}

class Init{
    static void main()
    { }
}

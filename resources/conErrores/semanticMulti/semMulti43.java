///[Error:f|10][Error:x|11][Error:c|12][Error:s|13][Error:+|14][Error:m2|15]
// Floats y coercion: literal double a float, float a int, constante fuera de char, coercion a String sin concatenar, concatenacion de boolean y argumento int no constante a char
class A1 {
    void m2(char c)
    {
    }

    void m1(int i)
    {
        float f = 2.5;
        int x = f;
        char c = 65536;
        String s = 'a';
        s = "a" + false;
        m2(i);
        float g = f + i;
    }
}

class Init{
    static void main()
    { }
}

///[Error:->|13][Error:n|14][Error:a|15][Error:k|16]
// Errores en lambdas sucesivas: el ambito de cada lambda se cierra aunque su chequeo falle
interface Op1 {
    int apply(int x);
}

class A1 {
    int a;

    void m1()
    {
        int n = 1;
        Op1 f = x -> true;
        Op1 g = x -> x + n;
        Op1 h = x -> a;
        Op1 k = (p, q) -> p;
        a = 2;
    }
}

class Init{
    static void main()
    { }
}

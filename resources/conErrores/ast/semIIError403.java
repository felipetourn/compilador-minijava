///[Error:super|12]
// Un double no se convierte a float en los argumentos de la llamada al constructor del padre - ln: 12
class Padre {
    Padre(float x)
    {
    }
}

class Hija extends Padre {
    Hija()
    {
        super(1.5);
    }
}

class Init{
    static void main()
    { }
}

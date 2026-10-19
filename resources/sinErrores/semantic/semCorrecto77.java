///[SinErrores]
// Sistema bancario con clase Cuenta, clase Banco, arreglo de cuentas,
// bucles, condicionales, this, null, operadores relacionales y logicos.

class Cuenta {
    private int saldo;
    private String titular;
    private boolean activa;

    Cuenta(String titular, int saldoInicial) {
        this.titular = titular;
        this.saldo = saldoInicial;
        this.activa = true;
    }

    Cuenta(String titular) {
        this.titular = titular;
        this.saldo = 0;
        this.activa = true;
    }

    public void depositar(int monto) {
        if (monto > 0) {
            if (this.activa) {
                this.saldo = this.saldo + monto;
            }
        }
    }

    public boolean retirar(int monto) {
        if (monto > 0) {
            if (this.activa) {
                if (this.saldo >= monto) {
                    this.saldo = this.saldo - monto;
                    return true;
                }
            }
        }
        return false;
    }

    public int getSaldo() {
        return this.saldo;
    }

    public String getTitular() {
        return this.titular;
    }

    public boolean estaActiva() {
        return this.activa;
    }

    public void desactivar() {
        this.activa = false;
    }
}

class Banco {
    private Cuenta[] cuentas;
    private int cantidad;

    Banco(int capacidad) {
        this.cuentas = new Cuenta[capacidad];
        this.cantidad = 0;
    }

    public boolean agregar(Cuenta c) {
        if (this.cantidad < this.cuentas.length) {
            if (c != null) {
                this.cuentas[this.cantidad] = c;
                this.cantidad = this.cantidad + 1;
                return true;
            }
        }
        return false;
    }

    public int totalSaldo() {
        int suma = 0;
        for (var i = 0; i < this.cantidad; i = i + 1) {
            var c = this.cuentas[i];
            if (c != null) {
                if (c.estaActiva()) {
                    suma = suma + c.getSaldo();
                }
            }
        }
        return suma;
    }

    public Cuenta buscarPorTitular(String nombre) {
        for (var i = 0; i < this.cantidad; i = i + 1) {
            var c = this.cuentas[i];
            if (c != null) {
                return c;
            }
        }
        return null;
    }
}

class App {
    static void main() {
        var b = new Banco(10);
        b.agregar(new Cuenta("Ana", 100));
        b.agregar(new Cuenta("Luis", 250));
        b.agregar(new Cuenta("Maria", 0));
        int total = b.totalSaldo();
        var c = b.buscarPorTitular("Ana");
        if (c != null) {
            c.depositar(50);
        }
    }
}

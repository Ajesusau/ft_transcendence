package com.transcendence.banco;

public class Cuenta {
    private final String nombre;
    private int saldo;
    private final int numeroCuenta;

    public Cuenta(int numeroCuenta, String nombre, int saldo) {
        this.numeroCuenta = numeroCuenta;
        this.nombre = nombre;
        this.saldo = saldo;
    }

    protected int getSaldo() {
        return this.saldo;
    }

    protected  void setSaldo(int cantidad) {
        this.saldo += cantidad;
    }

    protected  String getNombre() {
        return this.nombre;
    }

    protected  int getNumeroCuenta() {
        return this.numeroCuenta;
    }
}

package org.heriberto.app.cuenta;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Bank {
    private String nombre;
    private List<Cuenta> cuentas;

    public Bank() {
        this.cuentas = new ArrayList<>();
    }

    public Bank(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Cuenta> getCuentas() {
        return cuentas;
    }

    public void setCuentas(List<Cuenta> cuentas) {
        this.cuentas = cuentas;
    }


    public void addCuenta(Cuenta cuenta){
        this.cuentas.add(cuenta);
        cuenta.setBank(this);
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void transferir(Cuenta origen, Cuenta destino, BigDecimal monto){
        origen.debito(monto);
        destino.credito(monto);
    }
}

package org.heriberto.app.cuenta;

// Es más preciso trabajar con bigInteger o Big decimal para industrias financieras
import org.heriberto.app.exceptions.InsufficientFundsException;

import java.math.BigDecimal;
import java.util.Objects;

public class Cuenta {

    private String persona;
    private BigDecimal saldo;
    private Bank bank;

    public Cuenta(String persona, BigDecimal saldo) {
        this.persona =persona;
        this.saldo = saldo;
    }

    public String getPersona() {
        return persona;
    }

    public void setPersona(String persona) {
        this.persona = persona;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public Bank getBank() {
        return bank;
    }

    public void setBank(Bank bank) {
        this.bank = bank;
    }




    public void debito(BigDecimal monto){
        BigDecimal nuevoSaldo = this.saldo.subtract(monto);
        if(nuevoSaldo.compareTo(BigDecimal.ZERO)< 0){
            throw new InsufficientFundsException("Dinero insuficiente");
        }
        this.saldo = nuevoSaldo;
    }

    public void credito(BigDecimal monto){
        this.saldo = this.saldo.add(monto);
    }

/*
    @Override
    public boolean equals(Object object) {
        if(this == object) return true; // si la clase que se pasa por argumento es un objeto, retorna true
        if (object == null || this.getClass() != object.getClass()) return false; // si el objeto no es una clase, retorna false
        Cuenta cuenta = (Cuenta) object; // Instancia de la clase, por valor del objeto...
        return this.persona.equals(cuenta.getPersona()) && this.saldo.equals(cuenta.getSaldo()); // retornamos el resultado de
        // las validaciones dentro de la instancia y la clase
    }
*/

    @Override
    public boolean equals(Object object){
//        if(!(object instanceof Cuenta)) return false;
//        Cuenta cuenta = (Cuenta) object;

        if (!(object instanceof Cuenta cuenta)) return false;
        if(this.persona == null || this.saldo == null) return false;
        return this.persona.equals(cuenta.getPersona()) || this.saldo.equals(cuenta.getSaldo());
    }
    @Override
    public int hashCode() {
        return Objects.hash(persona, saldo);
    }
}

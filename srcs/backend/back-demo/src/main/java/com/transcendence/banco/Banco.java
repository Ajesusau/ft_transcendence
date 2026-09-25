package com.transcendence.banco;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;


@SpringBootApplication
@RestController
public class Banco {
        private static ArrayList<Cuenta> cuentas = new ArrayList<>();
    public static void main(String[] args) {
        Cuenta cuenta1 = new Cuenta(1, "Paco", 50);
        Cuenta cuenta2 = new Cuenta(2, "Pepe", 50);
        cuentas.add(cuenta1);
        cuentas.add(cuenta2);

        SpringApplication.run(Banco.class, args);
    }
    @GetMapping("/bank/transferencia")
    public String realizarTransferencia(@RequestParam int cuentaDestino, @RequestParam  int cuentaOrigen, @RequestParam int cantidad){
        Cuenta cuentaOrig = null;
        Cuenta cuentaDest = null;
        for(Cuenta c : cuentas){
           if(c.getNumeroCuenta() == cuentaDestino){
               cuentaDest = c;
           }
           if(c.getNumeroCuenta() == cuentaOrigen){
               cuentaOrig = c;
           }
        }
        if(cuentaOrig == null){
            return "Cuenta origen no entontrada";
        }else if(cuentaDest == null){
            return "Cuenta destino no entontrada";
        }else if(cuentaOrig.getSaldo() >= cantidad && cuentaOrig.getSaldo() > 0){
                cuentaDest.setSaldo(cantidad);
                cuentaOrig.setSaldo(-cantidad);
        } else {
            return "Saldo insuficiente";
        }
        return "Transferencia realizada";
    }
    @GetMapping("/bank/saldo")
    public String getSaldoCuenta(@RequestParam  int cuenta){
        for(Cuenta c : cuentas){
            if(c.getNumeroCuenta() == cuenta){
                return c.getNombre() + " tiene: " + c.getSaldo() + " euros";
            }
        }
        return "Cuenta no encontrada";
    }


    @GetMapping("/bank/saldo/cuenta1")
    public String getSaldoCuenta1(){
        for(Cuenta c : cuentas){
            if(c.getNumeroCuenta() == 1){
                return c.getNombre() + " tiene: " + c.getSaldo() + " euros";
            }
        }
        return "Cuenta no encontrada";
    }
}

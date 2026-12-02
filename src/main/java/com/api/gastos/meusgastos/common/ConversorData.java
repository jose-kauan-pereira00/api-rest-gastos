package com.api.gastos.meusgastos.common;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ConversorData {

    public static String converterDate(Date data) {
        SimpleDateFormat formatador = new SimpleDateFormat("dd/MM/YYYY HH:mm");
        return formatador.format(data);
    }
}

package br.edu.ifto.web.util;

import java.time.LocalDateTime;
import java.time.ZoneId;

public final class Datas {

    public static final ZoneId FUSO = ZoneId.of("America/Araguaina");

    private Datas() {
    }

    public static LocalDateTime agora() {
        return LocalDateTime.now(FUSO);
    }
}

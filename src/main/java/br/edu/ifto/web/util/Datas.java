package br.edu.ifto.web.util;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Fuso horário usado pela aplicação (Palmas-TO), independente do fuso do servidor/container.
 */
public final class Datas {
    public static final ZoneId ZONA = ZoneId.of("America/Araguaina");

    private Datas() {
    }

    public static LocalDateTime agora() {
        return LocalDateTime.now(ZONA);
    }
}

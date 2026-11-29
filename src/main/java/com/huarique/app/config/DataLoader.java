package com.huarique.app.config;

import com.huarique.app.entity.Reserva;
import com.huarique.app.entity.Sede;
import com.huarique.app.repository.ReservaRepository;
import com.huarique.app.repository.SedeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final SedeRepository sedeRepository;
    private final ReservaRepository reservaRepository;

    public DataLoader(SedeRepository sedeRepository, ReservaRepository reservaRepository) {
        this.sedeRepository = sedeRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override
    public void run(String... args) {
        if (sedeRepository.count() == 0) {
            sedeRepository.save(new Sede("Sede Castilla", "Av. Progreso 1213, Castilla - Piura"));
            sedeRepository.save(new Sede("Sede Ramón Castilla", "Av. Ramón Castilla 202, Castilla - Piura"));
        }

        if (reservaRepository.count() == 0) {
            List<Sede> sedes = sedeRepository.findAll();
            Sede sede = sedes.get(0);
            LocalDate base = LocalDate.now().plusDays(3);

            reservaRepository.save(new Reserva("Luis Ramírez", "987654321", sede, base, LocalTime.of(13, 0), 4));
            reservaRepository.save(new Reserva("María Torres", "976543210", sede, base, LocalTime.of(14, 30), 2));
            reservaRepository.save(new Reserva("Luis Ramírez", "987654321", sede, base.plusDays(1), LocalTime.of(20, 0), 6));
            reservaRepository.save(new Reserva("Carlos Vega", "965432109", sede, base.plusDays(2), LocalTime.of(19, 0), 3));
            reservaRepository.save(new Reserva("María Torres", "976543210", sede, base.plusDays(4), LocalTime.of(13, 30), 5));
            reservaRepository.save(new Reserva("Luis Ramírez", "987654321", sede, base.plusDays(5), LocalTime.of(21, 0), 2));
        }
    }
}
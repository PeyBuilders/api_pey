package com.pey.api.features.dashboard.application;

import com.pey.api.features.dashboard.application.services.MachineAccess;
import com.pey.api.features.dashboard.domain.entities.MachineRole;
import com.pey.api.features.dashboard.domain.entities.MachineViewer;
import com.pey.api.features.dashboard.domain.repositories.MachineViewerRepository;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MachineAccessTest {

    private static final Long OWNER = 1L;
    private static final Long JUDGE = 2L;
    private static final Long STRANGER = 3L;
    private static final Long MACHINE = 10L;

    private final List<MachineViewer> viewers = new ArrayList<>();
    private MachineAccess access;

    @BeforeEach
    void setUp() {
        Machine machine = Machine.builder().id(MACHINE).userId(OWNER).name("Prueba").active(true).build();
        MachineRepository machines = new MachineRepository() {
            public Machine save(Machine m) {
                return m;
            }

            public Optional<Machine> findById(Long id) {
                return MACHINE.equals(id) ? Optional.of(machine) : Optional.empty();
            }

            public Optional<Machine> findByApiKeyHash(String hash) {
                return Optional.empty();
            }

            public List<Machine> findByUserId(Long userId) {
                return OWNER.equals(userId) ? List.of(machine) : List.of();
            }

            public boolean existsByUserIdAndName(Long userId, String name) {
                return false;
            }
        };
        MachineViewerRepository viewerRepository = new MachineViewerRepository() {
            public MachineViewer save(MachineViewer viewer) {
                viewers.add(viewer);
                return viewer;
            }

            public boolean exists(Long machineId, Long userId) {
                return viewers.stream().anyMatch(v -> v.getMachineId().equals(machineId) && v.getUserId().equals(userId));
            }

            public void delete(Long machineId, Long userId) {
                viewers.removeIf(v -> v.getMachineId().equals(machineId) && v.getUserId().equals(userId));
            }

            public List<MachineViewer> findByMachineId(Long machineId) {
                return viewers;
            }

            public List<Long> findMachineIdsByUserId(Long userId) {
                return List.of();
            }
        };
        viewerRepository.save(MachineViewer.grant(MACHINE, OWNER, JUDGE));
        access = new MachineAccess(machines, viewerRepository);
    }

    @Test
    void elDuenoVeComoOwner() {
        assertEquals(MachineRole.OWNER, access.ensureCanView(OWNER, MACHINE));
    }

    @Test
    void elJuradoVeComoViewer() {
        assertEquals(MachineRole.VIEWER, access.ensureCanView(JUDGE, MACHINE));
    }

    @Test
    void elJuradoNoPuedeModificar() {
        assertThrows(MachineNotFoundException.class, () -> access.ensureOwner(JUDGE, MACHINE));
    }

    @Test
    void unDesconocidoNoVeNada() {
        assertThrows(MachineNotFoundException.class, () -> access.ensureCanView(STRANGER, MACHINE));
    }
}

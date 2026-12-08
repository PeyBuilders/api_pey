package com.pey.api.features.machines.domain;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.exceptions.InvalidMachineKeyException;
import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import com.pey.api.features.machines.infrastructure.adapters.Sha256MachineKeyService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MachineAuthenticatorTest {

    private final Sha256MachineKeyService keys = new Sha256MachineKeyService();
    private final InMemoryMachineRepository repository = new InMemoryMachineRepository();
    private final MachineAuthenticator authenticator = new MachineAuthenticator(repository, keys);

    @Test
    void autenticaConLaClaveCorrecta() {
        String key = keys.generate();
        Machine machine = repository.save(Machine.register(7L, "M1", null, keys.hash(key)));
        assertEquals(machine, authenticator.authenticate(key));
    }

    @Test
    void rechazaClaveIncorrectaVaciaONula() {
        repository.save(Machine.register(7L, "M1", null, keys.hash(keys.generate())));
        assertThrows(InvalidMachineKeyException.class, () -> authenticator.authenticate(keys.generate()));
        assertThrows(InvalidMachineKeyException.class, () -> authenticator.authenticate(" "));
        assertThrows(InvalidMachineKeyException.class, () -> authenticator.authenticate(null));
    }

    @Test
    void rechazaMaquinaDesactivada() {
        String key = keys.generate();
        Machine machine = repository.save(Machine.register(7L, "M1", null, keys.hash(key)));
        machine.deactivate();
        assertThrows(InvalidMachineKeyException.class, () -> authenticator.authenticate(key));
    }

    @Test
    void otroDuenoRecibeNoEncontrada() {
        Machine machine = Machine.register(7L, "M1", null, "h");
        assertThrows(MachineNotFoundException.class, () -> machine.ensureOwnedBy(8L));
    }
}

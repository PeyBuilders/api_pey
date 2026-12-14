package com.pey.api.features.machines.infrastructure.dependencies;

import com.pey.api.features.machines.application.services.SaleDeliveryRecorder;
import com.pey.api.features.machines.application.usecases.ReportDeviceDelivery;
import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.machines.domain.services.MachinePresence;
import com.pey.api.features.machines.infrastructure.controllers.DeviceDeliveryController;
import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.core.web.RequestReader;
import com.pey.api.features.machines.application.services.MachineResponder;
import com.pey.api.features.machines.application.services.OwnedMachineFinder;
import com.pey.api.features.machines.application.usecases.ActivateMachine;
import com.pey.api.features.machines.application.usecases.ConfirmMachineSaleDelivery;
import com.pey.api.features.machines.application.usecases.CreateMachine;
import com.pey.api.features.machines.application.usecases.DeactivateMachine;
import com.pey.api.features.machines.application.usecases.GetActiveMachineSale;
import com.pey.api.features.machines.application.usecases.GetMachine;
import com.pey.api.features.machines.application.usecases.GetMachineEvents;
import com.pey.api.features.machines.application.usecases.GetMyMachines;
import com.pey.api.features.machines.application.usecases.RecordHeartbeat;
import com.pey.api.features.machines.application.usecases.ReportMachineEvent;
import com.pey.api.features.machines.application.usecases.RotateMachineKey;
import com.pey.api.features.machines.application.usecases.UpdateMachine;
import com.pey.api.features.machines.domain.gateways.MachineKeyService;
import com.pey.api.features.machines.domain.repositories.MachineEventRepository;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import com.pey.api.features.machines.domain.repositories.MachineSaleRepository;
import com.pey.api.features.machines.domain.repositories.MachineStatusRepository;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import com.pey.api.features.machines.infrastructure.adapters.MachineEventJpaRepository;
import com.pey.api.features.machines.infrastructure.adapters.MachineJpaRepository;
import com.pey.api.features.machines.infrastructure.adapters.MachineStatusJpaRepository;
import com.pey.api.features.machines.infrastructure.adapters.MySQLMachineEventRepository;
import com.pey.api.features.machines.infrastructure.adapters.MySQLMachineRepository;
import com.pey.api.features.machines.infrastructure.adapters.MySQLMachineSaleRepository;
import com.pey.api.features.machines.infrastructure.adapters.MySQLMachineStatusRepository;
import com.pey.api.features.machines.infrastructure.adapters.Sha256MachineKeyService;
import com.pey.api.features.machines.infrastructure.controllers.DeviceController;
import com.pey.api.features.machines.infrastructure.controllers.MachineController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Clock;

@Configuration
public class MachineDependencies {
    @Bean
    public MachineRepository machineRepository(MachineJpaRepository jpaRepository) {
        return new MySQLMachineRepository(jpaRepository);
    }

    @Bean
    public MachineStatusRepository machineStatusRepository(MachineStatusJpaRepository jpaRepository) {
        return new MySQLMachineStatusRepository(jpaRepository);
    }

    @Bean
    public MachineEventRepository machineEventRepository(MachineEventJpaRepository jpaRepository) {
        return new MySQLMachineEventRepository(jpaRepository);
    }

    @Bean
    public MachineSaleRepository machineSaleRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLMachineSaleRepository(jdbcTemplate);
    }

    @Bean
    public MachineKeyService machineKeyService() {
        return new Sha256MachineKeyService();
    }

    @Bean
    public MachineAuthenticator machineAuthenticator(MachineRepository machineRepository, MachineKeyService keyService) {
        return new MachineAuthenticator(machineRepository, keyService);
    }

    @Bean
    public OwnedMachineFinder ownedMachineFinder(MachineRepository machineRepository) {
        return new OwnedMachineFinder(machineRepository);
    }

    @Bean
    public MachineResponder machineResponder(MachineStatusRepository statusRepository, Clock clock) {
        return new MachineResponder(statusRepository, clock);
    }

    @Bean
    public CreateMachine createMachine(MachineRepository machineRepository, MachineKeyService keyService,
                                       MachineResponder responder) {
        return new CreateMachine(machineRepository, keyService, responder);
    }

    @Bean
    public GetMyMachines getMyMachines(MachineRepository machineRepository, MachineResponder responder) {
        return new GetMyMachines(machineRepository, responder);
    }

    @Bean
    public GetMachine getMachine(OwnedMachineFinder finder, MachineResponder responder) {
        return new GetMachine(finder, responder);
    }

    @Bean
    public UpdateMachine updateMachine(OwnedMachineFinder finder, MachineRepository machineRepository,
                                       MachineResponder responder) {
        return new UpdateMachine(finder, machineRepository, responder);
    }

    @Bean
    public ActivateMachine activateMachine(OwnedMachineFinder finder, MachineRepository machineRepository,
                                           MachineResponder responder) {
        return new ActivateMachine(finder, machineRepository, responder);
    }

    @Bean
    public DeactivateMachine deactivateMachine(OwnedMachineFinder finder, MachineRepository machineRepository,
                                               MachineResponder responder) {
        return new DeactivateMachine(finder, machineRepository, responder);
    }

    @Bean
    public RotateMachineKey rotateMachineKey(OwnedMachineFinder finder, MachineRepository machineRepository,
                                             MachineKeyService keyService, MachineResponder responder) {
        return new RotateMachineKey(finder, machineRepository, keyService, responder);
    }

    @Bean
    public GetMachineEvents getMachineEvents(OwnedMachineFinder finder, MachineEventRepository eventRepository) {
        return new GetMachineEvents(finder, eventRepository);
    }

    @Bean
    public RecordHeartbeat recordHeartbeat(MachineAuthenticator authenticator, MachinePresence presence) {
        return new RecordHeartbeat(authenticator, presence);
    }

    @Bean
    public MachinePresence machinePresence(MachineStatusRepository statusRepository,
                                           MachineEventRepository eventRepository, Clock clock) {
        return new MachinePresence(statusRepository, eventRepository, clock);
    }

    @Bean
    public DeviceAccess deviceAccess(MachineAuthenticator authenticator, MachinePresence presence) {
        return new DeviceAccess(authenticator, presence);
    }

    @Bean
    public SaleDeliveryRecorder saleDeliveryRecorder(MachineSaleRepository saleRepository,
                                                     TransactionRunner transactionRunner, Clock clock) {
        return new SaleDeliveryRecorder(saleRepository, transactionRunner, clock);
    }

    @Bean
    public ReportDeviceDelivery reportDeviceDelivery(DeviceAccess deviceAccess, SaleDeliveryRecorder recorder) {
        return new ReportDeviceDelivery(deviceAccess, recorder);
    }

    @Bean
    public DeviceDeliveryController deviceDeliveryController(ReportDeviceDelivery reportDeviceDelivery,
                                                             RequestReader reader) {
        return new DeviceDeliveryController(reportDeviceDelivery, reader);
    }

    @Bean
    public GetActiveMachineSale getActiveMachineSale(
            MachineAuthenticator authenticator,
            RecordHeartbeat recordHeartbeat,
            MachineSaleRepository saleRepository
    ) {
        return new GetActiveMachineSale(authenticator, recordHeartbeat, saleRepository);
    }

    @Bean
    public ConfirmMachineSaleDelivery confirmMachineSaleDelivery(MachineAuthenticator authenticator,
                                                                 SaleDeliveryRecorder recorder) {
        return new ConfirmMachineSaleDelivery(authenticator, recorder);
    }

    @Bean
    public ReportMachineEvent reportMachineEvent(MachineAuthenticator authenticator,
                                                 MachineEventRepository eventRepository) {
        return new ReportMachineEvent(authenticator, eventRepository);
    }

    @Bean
    public MachineController machineController(CreateMachine createMachine, GetMyMachines getMyMachines,
                                               GetMachine getMachine, UpdateMachine updateMachine,
                                               ActivateMachine activateMachine, DeactivateMachine deactivateMachine,
                                               RotateMachineKey rotateMachineKey, GetMachineEvents getMachineEvents,
                                               RequestReader reader) {
        return new MachineController(createMachine, getMyMachines, getMachine, updateMachine, activateMachine,
                deactivateMachine, rotateMachineKey, getMachineEvents, reader);
    }

    @Bean
    public DeviceController deviceController(
            RecordHeartbeat recordHeartbeat,
            ReportMachineEvent reportMachineEvent,
            GetActiveMachineSale getActiveMachineSale,
            ConfirmMachineSaleDelivery confirmMachineSaleDelivery,
            RequestReader reader
    ) {
        return new DeviceController(recordHeartbeat, reportMachineEvent, getActiveMachineSale,
                confirmMachineSaleDelivery, reader);
    }
}

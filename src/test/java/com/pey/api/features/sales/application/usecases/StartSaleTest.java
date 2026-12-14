package com.pey.api.features.sales.application.usecases;

import com.pey.api.features.sales.application.services.SaleReserver;
import com.pey.api.features.products.domain.repositories.ProductRepository;
import com.pey.api.features.products.domain.entities.Product;
import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.charges.domain.entities.CodiQr;
import com.pey.api.features.charges.domain.entities.CodiTransaction;
import com.pey.api.features.charges.domain.exceptions.PaymentProviderException;
import com.pey.api.features.charges.domain.gateways.CodiGateway;
import com.pey.api.features.inventory.domain.entities.LaneStock;
import com.pey.api.features.inventory.domain.entities.StockStatus;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import com.pey.api.features.lanes.domain.entities.Lane;
import com.pey.api.features.lanes.domain.exceptions.LaneNotFoundException;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.sales.application.dto.request.StartSaleRequest;
import com.pey.api.features.sales.application.dto.response.StartSaleResponse;
import com.pey.api.features.sales.domain.entities.CodiCharge;
import com.pey.api.features.sales.domain.entities.Sale;
import com.pey.api.features.sales.domain.entities.SaleStatus;
import com.pey.api.features.sales.domain.exceptions.ActiveSaleException;
import com.pey.api.features.sales.domain.exceptions.SaleUnavailableException;
import com.pey.api.features.sales.domain.repositories.CodiChargeRepository;
import com.pey.api.features.sales.domain.repositories.MachineSaleLock;
import com.pey.api.features.sales.domain.repositories.SaleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartSaleTest {

    private static final Long MACHINE_ID = 7L;
    private static final Long LANE_ID = 3L;
    private static final Long PRODUCT_ID = 5L;

    private final List<Sale> sales = new ArrayList<>();
    private final List<CodiCharge> charges = new ArrayList<>();
    private final List<Long> locked = new ArrayList<>();
    private final List<Long> discarded = new ArrayList<>();
    private Sale activeSale;
    private boolean productActive;
    private boolean enabled;
    private int available;
    private String productName;
    private boolean peyFails;
    private String concept;
    private int expiration;
    private BigDecimal chargedAmount;
    private Map<String, String> metadata;

    private StartSale startSale;

    @BeforeEach
    void setUp() {
        enabled = true;
        productActive = true;
        available = 2;
        productName = "Agua";
        Machine machine = Machine.builder().id(MACHINE_ID).userId(1L).name("M").active(true).build();
        Lane lane = Lane.builder().id(LANE_ID).machineId(MACHINE_ID).laneNumber(1).productId(PRODUCT_ID)
                .price(new BigDecimal("15.50")).capacity(10).enabled(true).build();

        DeviceAccess deviceAccess = new DeviceAccess(null, null) {
            @Override
            public Machine open(String rawKey) {
                return machine;
            }
        };
        MachineSaleLock lock = locked::add;
        SaleRepository saleRepository = new SaleRepository() {
            @Override
            public Sale save(Sale sale) {
                Sale saved = sale.id() == null ? sale.withId((long) sales.size() + 1) : sale;
                sales.add(saved);
                return saved;
            }

            @Override
            public Optional<Sale> findActiveByMachineId(Long machineId) {
                return Optional.ofNullable(activeSale);
            }

            @Override
            public Optional<Sale> findByIdAndMachineId(Long saleId, Long machineId) {
                return Optional.empty();
            }

            @Override
            public void discardCreated(Long saleId) {
                discarded.add(saleId);
            }

            @Override
            public void cancelUnpaid(Long saleId, LocalDateTime cancelledAt) {
            }
        };
        CodiChargeRepository chargeRepository = new CodiChargeRepository() {
            @Override
            public CodiCharge save(CodiCharge charge) {
                charges.add(charge);
                return charge;
            }

            @Override
            public Optional<CodiCharge> findBySaleId(Long saleId) {
                return charges.stream().filter(charge -> charge.saleId().equals(saleId)).findFirst();
            }
        };
        ProductRepository productRepository = mock(ProductRepository.class);
        when(productRepository.findById(PRODUCT_ID)).thenAnswer(call -> Optional.of(
                Product.builder().id(PRODUCT_ID).userId(1L).name("Agua").active(productActive).build()));
        LaneRepository laneRepository = new LaneRepositoryStub(lane);
        LaneStockRepository stockRepository = new LaneStockRepository() {
            @Override
            public Optional<LaneStock> findByLaneId(Long laneId) {
                return Optional.of(LaneStock.builder().laneId(LANE_ID).productId(PRODUCT_ID).productName(productName)
                        .price(new BigDecimal("15.50")).capacity(10).enabled(enabled).stock(available)
                        .available(available).status(StockStatus.OK).build());
            }

            @Override
            public List<LaneStock> findByMachineId(Long machineId) {
                return List.of();
            }
        };
        CodiGateway gateway = new CodiGateway() {
            @Override
            public CodiQr createQr(BigDecimal amount, String conceptValue, int expirationSeconds,
                                   Map<String, String> metadataValue) {
                if (peyFails) {
                    throw new PaymentProviderException("Pey no pudo crear el cobro");
                }
                chargedAmount = amount;
                concept = conceptValue;
                expiration = expirationSeconds;
                metadata = metadataValue;
                return new CodiQr("IDC1", "qr-string", LocalDateTime.of(2030, 1, 1, 0, 0));
            }

            @Override
            public Optional<CodiTransaction> findTransaction(String transactionId) {
                return Optional.empty();
            }
        };
        Clock clock = Clock.fixed(Instant.parse("2030-01-01T00:00:00Z"), ZoneOffset.UTC);

        SaleReserver reserver = new SaleReserver(lock, saleRepository, chargeRepository, laneRepository,
                stockRepository, productRepository, clock);
        startSale = new StartSale(deviceAccess, reserver, saleRepository, chargeRepository, gateway,
                new DirectTransactionRunner(), clock);
    }

    private StartSaleResponse start() {
        return startSale.execute("mk_x", new StartSaleRequest(1));
    }

    @Test
    void creaLaVentaConElPrecioDelCarrilYElQr() {
        StartSaleResponse response = start();

        assertEquals("qr-string", response.qrString());
        assertEquals(new BigDecimal("15.50"), chargedAmount);
        assertEquals(360, expiration);
        assertEquals(String.valueOf(response.saleId()), metadata.get("saleId"));
        assertEquals(SaleStatus.QR_SHOWN, sales.get(sales.size() - 1).status());
        assertEquals(1, charges.size());
        assertEquals("IDC1", charges.get(0).externalId());
    }

    @Test
    void bloqueaLaMaquinaAntesDeValidar() {
        start();

        assertEquals(List.of(MACHINE_ID), locked);
    }

    @Test
    void rechazaUnaSegundaVentaActiva() {
        activeSale = new Sale(50L, 99L, PRODUCT_ID, BigDecimal.TEN, SaleStatus.QR_SHOWN, null, null, null, null);

        assertThrows(ActiveSaleException.class, this::start);
        assertTrue(sales.isEmpty());
    }

    @Test
    void repiteElMismoQrSiElCarrilYaTieneUnoVigente() {
        activeSale = new Sale(50L, LANE_ID, PRODUCT_ID, BigDecimal.TEN, SaleStatus.QR_SHOWN, null, null, null, null);
        charges.add(new CodiCharge(50L, "IDC0", "qr-anterior", LocalDateTime.of(2030, 1, 1, 0, 5)));

        StartSaleResponse response = start();

        assertEquals(50L, response.saleId());
        assertEquals("qr-anterior", response.qrString());
        assertEquals(300L, response.expiresInSeconds());
        assertTrue(sales.isEmpty());
    }

    @Test
    void rechazaProductoDesactivado() {
        productActive = false;

        assertThrows(SaleUnavailableException.class, this::start);
    }

    @Test
    void rechazaCarrilDeshabilitado() {
        enabled = false;

        assertThrows(SaleUnavailableException.class, this::start);
    }

    @Test
    void rechazaCarrilSinExistenciasDisponibles() {
        available = 0;

        assertThrows(SaleUnavailableException.class, this::start);
    }

    @Test
    void rechazaCarrilInexistente() {
        assertThrows(LaneNotFoundException.class, () -> startSale.execute("mk_x", new StartSaleRequest(9)));
    }

    @Test
    void recortaElConceptoAlLimiteDePey() {
        productName = "Refresco de cola sabor limon con extra azucar y vitaminas";

        start();

        assertEquals(40, concept.length());
        assertTrue(concept.startsWith("Venta Refresco de cola"));
    }

    @Test
    void conceptoCortoVaCompleto() {
        start();

        assertEquals("Venta Agua", concept);
    }

    @Test
    void siPeyFallaNoGuardaElCobroYPropagaElError() {
        peyFails = true;

        assertThrows(PaymentProviderException.class, this::start);
        assertTrue(charges.isEmpty());
        assertEquals(List.of(1L), discarded);
    }
}

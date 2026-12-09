package com.pey.api.features.machines.application.dto;

import com.pey.api.features.machines.application.dto.request.UpdateMachineRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UpdateMachineRequestTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private List<String> invalidFields(String latitude, String longitude) {
        UpdateMachineRequest request = new UpdateMachineRequest("Expendedora 1", null,
                latitude == null ? null : new BigDecimal(latitude),
                longitude == null ? null : new BigDecimal(longitude));
        return validator.validate(request).stream().map(v -> v.getPropertyPath().toString()).sorted().toList();
    }

    @Test
    void aceptaAmbasONinguna() {
        assertEquals(List.of(), invalidFields(null, null));
        assertEquals(List.of(), invalidFields("19.432608123456789", "-99.133209"));
        assertEquals(List.of(), invalidFields("-90", "180"));
    }

    @Test
    void conUnaSolaSenalaLaQueFalta() {
        assertEquals(List.of("longitude"), invalidFields("19.4", null));
        assertEquals(List.of("latitude"), invalidFields(null, "-99.1"));
    }

    @Test
    void fueraDeRangoSenalaElCampo() {
        assertEquals(List.of("latitude"), invalidFields("90.1", "0"));
        assertEquals(List.of("longitude"), invalidFields("0", "-180.1"));
    }
}

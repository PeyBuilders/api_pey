package com.pey.api.core.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.List;

public class PresentTogetherValidator implements ConstraintValidator<PresentTogether, Record> {

    private List<String> fields;

    @Override
    public void initialize(PresentTogether constraint) {
        fields = List.of(constraint.fields());
    }

    @Override
    public boolean isValid(Record record, ConstraintValidatorContext context) {
        List<String> missing = fields.stream().filter(field -> valueOf(record, field) == null).toList();
        if (missing.isEmpty() || missing.size() == fields.size()) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        missing.forEach(field -> context
                .buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode(field)
                .addConstraintViolation());
        return false;
    }

    private Object valueOf(Record record, String field) {
        return Arrays.stream(record.getClass().getRecordComponents())
                .filter(component -> component.getName().equals(field))
                .findFirst()
                .map(component -> {
                    try {
                        return component.getAccessor().invoke(record);
                    } catch (ReflectiveOperationException e) {
                        throw new IllegalStateException(e);
                    }
                })
                .orElse(null);
    }
}

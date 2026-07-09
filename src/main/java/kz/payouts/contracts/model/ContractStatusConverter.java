package kz.payouts.contracts.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;


@Converter(autoApply = true)
public class ContractStatusConverter implements AttributeConverter<ContractStatus, String> {

    @Override
    public String convertToDatabaseColumn(ContractStatus attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public ContractStatus convertToEntityAttribute(String dbData) {
        return dbData == null ? null : ContractStatus.fromValue(dbData);
    }
}

package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.Description;
import at.spengergasse.galic.kalender.domain.richtypes.RichType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.function.Function;

public abstract class AbstractRichTypeConverter<RT extends RichType<DBT>, DBT> implements AttributeConverter<RT, DBT> {

    private final Function<DBT, RT> constructor;

    protected AbstractRichTypeConverter(Function<DBT, RT> constructor){
        this.constructor = constructor;
    }


    @Override
    public final DBT convertToDatabaseColumn(RT attribute){
        return (attribute == null) ? null : attribute.value();
    }

    @Override
    public final RT convertToEntityAttribute(DBT dbData){
        return (dbData == null) ? null : constructor.apply(dbData);
    }
}

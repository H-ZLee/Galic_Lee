package at.spengergasse.galic.kalender.persistence.converters;

import at.spengergasse.galic.kalender.domain.richtypes.RichType;
import com.sun.tools.jconsole.JConsoleContext;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class AbstractRichTypeConverterTest {

    record TestRichType(String value) implements RichType<String>{ }

    class TestRichTypeConverter extends AbstractRichTypeConverter<TestRichType, String>{
        protected TestRichTypeConverter(){
            super(TestRichType::new);
        }
    }

    private TestRichTypeConverter converter = new TestRichTypeConverter();
    @Test
    void whenConvertingNullShouldReturnNull(){
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();

    }

    @Test
    void whenConvertingNonNullValueShouldReturnCorrectMapping(){
        var dbValue = "Test";
        var richType = new TestRichType(dbValue);
        assertThat(converter.convertToDatabaseColumn(richType)).isEqualTo(dbValue);
        assertThat(converter.convertToEntityAttribute(dbValue)).isEqualTo(richType);

        assertThat(converter.convertToDatabaseColumn(converter.convertToEntityAttribute(dbValue))).isEqualTo(dbValue);
    }
}
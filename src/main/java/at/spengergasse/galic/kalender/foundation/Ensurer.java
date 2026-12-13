package at.spengergasse.galic.kalender.foundation;

public class Ensurer {
    public static <T> T ensureNotNull(T object){
        if (object == null) {
            throw new IllegalArgumentException("Argument must not be null!");
        }
        return object;
    }

    public static String ensureNotBlank(String value){
        if(ensureNotNull(value).isBlank()){
            var msg = "String value must not be blank, was: '%s'!".formatted(value);
            throw new IllegalArgumentException(msg);
        }
        return value;

    }

    public static String ensureMaxLength(String value, int maxLength){
        if(ensureNotBlank(value).length() > maxLength){
            var msg = "String value must not be longer than %d, was: '%s' (%d)!".formatted(maxLength, value, value.length());
            throw new IllegalArgumentException(msg);
        }
        return value;
    }

    public static Double ensureWithinRange(Double value, Double lowerBound, Double upperBound){
        ensureNotNull(value);
        ensureNotNull(lowerBound);
        ensureNotNull(upperBound);
        if(!Double.isFinite(value) || value < lowerBound || value > upperBound){
            var msg = "Value must be within range %f .. %f but was : %f! ".formatted(lowerBound, upperBound, value);
            throw new IllegalArgumentException(msg);
        }
        return value;
    }
}

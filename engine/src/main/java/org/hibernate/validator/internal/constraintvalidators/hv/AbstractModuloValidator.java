package org.hibernate.validator.internal.constraintvalidators.hv;

import java.lang.annotation.Annotation;
import java.math.BigInteger;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Base class for validators that check modular arithmetic conditions
 * ({@code value % divisor == expectedRemainder}).
 *
 * @author Koen Aers
 */
public abstract class AbstractModuloValidator<A extends Annotation, T extends Number>
		implements ConstraintValidator<A, T> {

	private long divisor;
	private long expectedRemainder;

	protected void init(long divisor, long expectedRemainder) {
		this.divisor = divisor;
		this.expectedRemainder = expectedRemainder;
	}

	@Override
	public boolean isValid(T value, ConstraintValidatorContext context) {
		if ( value == null ) {
			return true;
		}
		return modulo( value ) == expectedRemainder;
	}

	private long modulo(T value) {
		if ( value instanceof BigInteger ) {
			return ( (BigInteger) value ).mod( BigInteger.valueOf( divisor ) ).longValue();
		}
		long longValue = value.longValue();
		long result = longValue % divisor;
		// calculate the true modulo since '%' is a remainder operation
		return result < 0 ? result + divisor : result;
	}
}

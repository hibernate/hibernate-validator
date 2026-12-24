package org.hibernate.validator.internal.constraintvalidators.hv;

import java.lang.annotation.Annotation;
import java.lang.invoke.MethodHandles;
import java.math.BigInteger;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.hibernate.validator.internal.util.logging.Log;
import org.hibernate.validator.internal.util.logging.LoggerFactory;

/**
 * Base class for validators that check modular arithmetic conditions
 * ({@code value % divisor == expectedRemainder}).
 *
 * @author Koen Aers
 */
public abstract class AbstractModuloValidator<A extends Annotation, T extends Number>
		implements ConstraintValidator<A, T> {

	private static final Log LOG = LoggerFactory.make( MethodHandles.lookup() );

	private long divisor;
	private BigInteger bigIntegerDivisor;
	private long expectedRemainder;

	protected void init(long divisor, long expectedRemainder) {
		if ( divisor <= 0 ) {
			throw LOG.getDivisorMustBeGreaterThanZeroException();
		}
		this.divisor = divisor;
		this.bigIntegerDivisor = BigInteger.valueOf( divisor );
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
			return ( (BigInteger) value ).mod( bigIntegerDivisor ).longValue();
		}
		long longValue = value.longValue();
		long result = longValue % divisor;
		// calculate the true modulo since '%' is a remainder operation
		return result < 0 ? result + divisor : result;
	}
}

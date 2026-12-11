package org.hibernate.validator.internal.constraintvalidators.hv;

import java.math.BigInteger;

import org.hibernate.validator.constraints.MultipleOf;

/**
 * @author Koen Aers
 */
public class MultipleOfValidatorForBigInteger extends AbstractModuloValidator<MultipleOf, BigInteger> {

	@Override
	public void initialize(MultipleOf constraintAnnotation) {
		init( constraintAnnotation.value(), 0 );
	}
}

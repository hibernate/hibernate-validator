package org.hibernate.validator.internal.constraintvalidators.hv;

import org.hibernate.validator.constraints.MultipleOf;

/**
 * @author Koen Aers
 */
public class MultipleOfValidatorForInteger extends AbstractModuloValidator<MultipleOf, Integer> {

	@Override
	public void initialize(MultipleOf constraintAnnotation) {
		init( constraintAnnotation.value(), 0 );
	}
}
